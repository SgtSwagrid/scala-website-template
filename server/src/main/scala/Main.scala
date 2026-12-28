package com.alecdorrington.server

import cats.effect.{IO, Resource, ResourceApp}
import cats.effect.std.Dispatcher
import cats.syntax.all.*
import com.alecdorrington.server.config.Env
import com.alecdorrington.server.services.{CoreService, Service}
import sttp.tapir.server.metrics.prometheus.PrometheusMetrics
import sttp.tapir.server.netty.NettySocketConfig
import sttp.tapir.server.netty.cats.{NettyCatsServer, NettyCatsServerOptions}
import sttp.tapir.swagger.bundle.SwaggerInterpreter

object Main extends ResourceApp.Forever:

  /** Every service of this application. Each new one is to be added here. */
  private val services: List[Service] = List(CoreService)

  /**
    * The main entry point for this application. To run, use "sbt dev".
    *
    * @param args
    *   Unused.
    */
  def run(args: List[String]) =

    Dispatcher
      .parallel[IO]
      .flatMap: dispatcher =>
        val api          = services.flatMap(_.all)
        val interceptors =
          NettyCatsServerOptions.customiseInterceptors[IO](dispatcher)
        // The documentation and the metrics are for development only. In
        // production, anybody who can reach the website could read them.
        val (options, endpoints) =
          if Env.devMode then
            val metrics = PrometheusMetrics.default[IO]()
            val counted =
              interceptors.metricsInterceptor(metrics.metricsInterceptor())
            (counted.options, api ++ docs(api) :+ metrics.metricsEndpoint)
          else (interceptors.options, api)
        val server = NettyCatsServer(options)
          .host(Env.host)
          .port(Env.port)
          // A restarted server may bind its port while connections to the one
          // before it are still closing, as they are after a hot reload:
          .modifyConfig(_.socketConfig(
            NettySocketConfig.default.withReuseAddress,
          ))
          .addEndpoints(endpoints)
        Resource.make(server.start())(_.stop()).as(())

  /**
    * Endpoints used to browse the documentation of the whole `api` at `/docs`,
    * generated from its specification using [Swagger](https://swagger.io/).
    */
  private def docs(api: List[Service.Endpoint]): List[Service.Endpoint] =
    SwaggerInterpreter().fromServerEndpoints(api, Env.name, Env.version)
