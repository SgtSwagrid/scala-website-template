import java.io.{InputStream, IOException}
import java.net.URI
import java.nio.channels.FileChannel
import java.nio.file.{Files, StandardCopyOption, StandardOpenOption}
import java.security.{DigestInputStream, MessageDigest}
import sbt.*
import sbt.Keys.*
import sbt.internal.util.MessageOnlyException
import scala.sys.process.Process
import scala.util.Using

/**
  * The Node.js that runs whatever a build compiles to JavaScript, such as the
  * tests of a Scala.js project, so that nobody need install one. It is
  * downloaded from nodejs.org when a task first asks for it, at the version
  * fixed here, and checked against the SHA-256 written here before it is
  * unpacked. No other is ever used, not even one on the `PATH`, so that the
  * same Node.js runs everywhere.
  *
  * It is kept beside sbt's own cache, outside any repository, where every build
  * shares it and `clean` leaves it be. A build that compiles nothing to
  * JavaScript never asks for it, and so downloads nothing.
  */
object ManagedNode extends AutoPlugin:

  override def trigger = allRequirements

  /**
    * The executable of Node.js, which is first downloaded if it is not there.
    * It is never cached, so that it is downloaded again once deleted.
    */
  lazy val nodeExecutable = taskKey[File](
    "The executable of Node.js, which is first downloaded if it is not there.",
  )

  /**
    * The version of Node.js, taken from its Active LTS line. To move to
    * another, change this, and replace each of the [[checksums]] with that of
    * the same archive in `https://nodejs.org/dist/v<version>/SHASUMS256.txt`.
    */
  private val version = "26.15.1"

  /**
    * The SHA-256 of the archive of this [[version]] for each platform that
    * Node.js is downloaded for, as Node.js names them.
    */
  private val checksums = Map(
    "linux-x64" ->
      "1866b4e5a0116e006cdffd40c32980429760613406df18fa5e8900efd0a662cd",
    "linux-arm64" ->
      "445cbe20f8dd106dabd470c81bcb0f7758684dac81dc2b68dffcb8af6de927b5",
    "darwin-x64" ->
      "e03baed9ebdf74d98987bff133984d3546458ace517fe6669c6e995ff0c61a32",
    "darwin-arm64" ->
      "61736b6519adcc3142aba5a7cffe0763cd750f96b58a27ea4c95f109d9fe6515",
    "win-x64" ->
      "d2547f11d5f9b9d227c73ae32ce7c47ea9acfdf1fe77421268909c5e0c37de1e",
    "win-arm64" ->
      "41319cc1ed09ff2ec785fcc23343867d03e9479c5ebed3546a7fa50fb220729a",
  )

  /** Node.js's name for each operating system, by how its own name starts. */
  private val systems = Seq(
    "linux"   -> "linux",
    "mac"     -> "darwin",
    "windows" -> "win",
  )

  /** Node.js's name for each processor architecture, by the JVM's. */
  private val processors = Map(
    "amd64"   -> "x64",
    "x86_64"  -> "x64",
    "aarch64" -> "arm64",
    "arm64"   -> "arm64",
  )

  /** How long to wait for nodejs.org to answer, in milliseconds. */
  private val patience = 60000

  /** How many times to try a move that Windows may briefly refuse. */
  private val attempts = 20

  override lazy val globalSettings = Seq(nodeExecutable := Def.uncached {
    val cache = localCacheDirectory.value.getParentFile / "node"
    installed(cache, streams.value.log)
  })

  /**
    * The executable of the Node.js kept in `cache`, which is first installed
    * there if it is not whole.
    */
  private def installed(cache: File, log: Logger): File =
    val home = cache / distribution
    if !executable(home).isFile then
      locked(cache / s"$distribution.lock")(install(home, log))
    executable(home)

  /**
    * The name of the distribution of Node.js for this platform, which is that
    * of its archive, and of the one directory which that unpacks to.
    */
  private lazy val distribution: String = s"node-v$version-$platform"

  /** This platform, as Node.js names it, such as `linux-x64`. */
  private lazy val platform: String =
    val system    = sys.props("os.name").toLowerCase
    val processor = sys.props("os.arch").toLowerCase
    systems
      .collectFirst { case (start, name) if system.startsWith(start) => name }
      .zip(processors.get(processor))
      .map((system, processor) => s"$system-$processor")
      .filter(checksums.contains)
      .getOrElse(unsupported)

  /** Fails, as there is no Node.js to download for this platform. */
  private def unsupported: Nothing =
    val platform  = s"${ sys.props("os.name") } on ${ sys.props("os.arch") }"
    val supported = checksums.keys.toSeq.sorted.mkString(", ")
    throw MessageOnlyException(
      s"There is no Node.js to download for $platform, only for $supported.",
    )

  private lazy val windows: Boolean = platform.startsWith("win")

  /** Where the executable is in the directory `home` of a distribution. */
  private def executable(home: File): File =
    if windows then home / "node.exe" else home / "bin" / "node"

  /**
    * Runs `action` while holding a lock on `file`, which no other thread, nor
    * any other process, holds at once.
    */
  private def locked[A](file: File)(action: => A): A = synchronized {
    Files.createDirectories(file.toPath.getParent)
    val options = Seq(
      StandardOpenOption.CREATE,
      StandardOpenOption.WRITE,
    )
    Using.resource(FileChannel.open(file.toPath, options*)): channel =>
      Using.resource(channel.lock())(_ => action)
  }

  /**
    * Installs the distribution as the directory `home`, unless another process
    * has done so since. It is unpacked beside `home` and only then moved there,
    * in one step, so that `home` is never a part of a distribution. Whatever an
    * earlier attempt left behind is cleared first, as the lock is held.
    */
  private def install(home: File, log: Logger): Unit =
    if !executable(home).isFile then
      val cache = home.getParentFile
      IO.delete((cache * s"$distribution.tmp*").get() :+ home)
      val work = Files
        .createTempDirectory(cache.toPath, s"$distribution.tmp")
        .toFile
      try
        unpack(downloaded(work, log), work)
        move(work / distribution, home, attempts)
        log.info(s"Installed Node.js $version in $home.")
      finally IO.delete(work)

  /**
    * The archive of the distribution, downloaded into `directory`. It fails,
    * leaving nothing, unless the archive has the SHA-256 expected of it.
    */
  private def downloaded(directory: File, log: Logger): File =
    val archive = distribution + (if windows then ".zip" else ".tar.gz")
    val url     = s"https://nodejs.org/dist/v$version/$archive"
    log.info(s"Downloading Node.js $version from $url.")
    val found = fetch(url, directory / archive)
    if found != checksums(platform) then
      throw MessageOnlyException(
        s"The SHA-256 of $url is $found, not ${ checksums(platform) } as " +
          "expected, so it is not used.",
      )
    log.info(s"Verified the SHA-256 of $archive.")
    directory / archive

  /** The SHA-256 of what `url` serves, which is written to `file`. */
  private def fetch(url: String, file: File): String =
    val digest = MessageDigest.getInstance("SHA-256")
    try
      Using.resource(DigestInputStream(open(url), digest)): content =>
        Files.copy(content, file.toPath)
    catch
      case error: IOException => throw MessageOnlyException(
          s"Node.js could not be downloaded from $url: $error",
        )
    digest.digest.map("%02x".format(_)).mkString

  /** What `url` serves, through the proxy that the JVM is set to use, if any. */
  private def open(url: String): InputStream =
    val connection = URI(url).toURL.openConnection()
    connection.setConnectTimeout(patience)
    connection.setReadTimeout(patience)
    connection.getInputStream

  /**
    * Unpacks `archive` into `directory`: with `tar` where it is a tarball, as
    * the JDK reads none, and a system that Node.js publishes one for has it.
    */
  private def unpack(archive: File, directory: File): Unit =
    if windows then IO.unzip(archive, directory)
    else
      val tar = Seq(
        "tar",
        "-xzf",
        archive.getPath,
        "-C",
        directory.getPath,
      )
      val exit =
        try Process(tar).!
        catch case _: IOException => -1
      if exit != 0 then
        throw MessageOnlyException(s"`tar` could not unpack $archive.")

  /**
    * Moves the directory `from` to `to` in one step. Windows refuses while
    * another program reads a file in it, as a virus scanner does one newly
    * written, so it is tried again for a while.
    */
  private def move(from: File, to: File, attempts: Int): Unit =
    try
      Files.move(
        from.toPath,
        to.toPath,
        StandardCopyOption.ATOMIC_MOVE,
      )
    catch
      case _: IOException if windows && attempts > 1 =>
        Thread.sleep(500)
        move(from, to, attempts - 1)
