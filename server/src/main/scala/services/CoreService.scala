package com.alecdorrington.server
package services

import com.alecdorrington.assetloader.AssetLoader
import com.alecdorrington.assetloader.tapir.AssetService
import com.alecdorrington.server.api.CoreApi
import com.alecdorrington.server.config.Env
import com.alecdorrington.server.html.Template
import sttp.tapir.*

/**
  * The implementation of the API endpoints specified in
  * [[com.alecdorrington.server.api.CoreApi CoreApi]]. These are general
  * endpoints which are used across the entire application.
  */
object CoreService extends Service("core"):

  /**
    * An endpoint that serves static files from the client's "resources"
    * directory. Returns `304 Not Modified` if the client's cached ETag matches.
    */
  lazy val assets: Endpoint = CoreApi
    .assets
    .serverLogicPure:
      AssetService.serverLogic:
        AssetLoader(
          Env.assetsDir,
          if Env.devMode then 0 else 3600,
        )

  /**
    * An endpoint that establishes a websocket connection so that the client is
    * able to detect when the server has been restarted, at which time the
    * client will proceed by reloading the page.
    *
    * @note
    *   Only available in development mode.
    */
  lazy val hotReload: Endpoint = CoreApi
    .hotReload
    .serverLogicSuccessPure: _ =>
      in => in.map(_ => "ok")

  /**
    * A health check endpoint that confirms the server is running and able to
    * accept requests.
    */
  lazy val health: Endpoint = CoreApi
    .health
    .serverLogicSuccessPure: _ =>
      "OK"

  /** Serves the index page of the website. */
  lazy val index: Endpoint = CoreApi
    .index
    .serverLogicSuccessPure: _ =>
      Template(
        viewName = "IndexView",
        pageTitle = "My Website",
      )

  lazy val api: List[Endpoint] = List(assets, health, index) ++
    Option.when(Env.devMode)(hotReload)
