package com.alecdorrington.server
package api

import cats.effect.IO
import com.alecdorrington.assetloader.tapir.AssetApi
import sttp.capabilities.fs2.Fs2Streams
import sttp.tapir.*

/** These are general endpoints which are used across the entire application. */
object CoreApi:

  /** An endpoint that serves static files from the client's resources. */
  val assets = AssetApi("assets").publicEndpoint

  /**
    * An endpoint that establishes a websocket connection so that the client is
    * able to detect when the server has been restarted, at which time the
    * client will proceed by reloading the page.
    *
    * @note
    *   Only available in development mode.
    */
  val hotReload = endpoint
    .get
    .in("hot-reload")
    .out(
      webSocketBody[
        String,
        CodecFormat.TextPlain,
        String,
        CodecFormat.TextPlain,
      ](Fs2Streams[IO]),
    )

  /**
    * A health check endpoint that confirms the server is running and able to
    * accept requests.
    */
  val health = endpoint.get.in("health").out(stringBody)

  /** Serves the index page of the website. */
  val index = endpoint.get.in("").out(htmlBodyUtf8)
