package com.alecdorrington.server
package services

import cats.effect.IO
import sttp.capabilities.WebSockets
import sttp.capabilities.fs2.Fs2Streams
import sttp.tapir.server.ServerEndpoint

/**
  * The base trait for all API services in this application. Each service is a
  * thematic grouping of API endpoint implementations.
  *
  * @param serviceName
  *   The name for this service, which its endpoints are grouped under in the
  *   API documentation.
  */
trait Service(serviceName: String):

  /** The kinds of capabilities that API endpoints in this application have. */
  final type Capabilities = Service.Capabilities

  /** The type of all API endpoints in this application. */
  final type Endpoint = Service.Endpoint

  /** A collection of all endpoints implemented in this service. */
  def api: List[Endpoint]

  /** The endpoints of [[api]], each grouped under this service's name. */
  final lazy val all: List[Endpoint] = api.map(_.tag(serviceName))

object Service:

  /** The kinds of capabilities that API endpoints in this application have. */
  type Capabilities = WebSockets & Fs2Streams[IO]

  /** The type of all API endpoints in this application. */
  type Endpoint = ServerEndpoint[Capabilities, IO]
