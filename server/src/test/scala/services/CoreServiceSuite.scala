package com.alecdorrington.server
package services

import cats.effect.IO
import munit.CatsEffectSuite
import sttp.client3.*
import sttp.client3.testing.SttpBackendStub
import sttp.model.StatusCode
import sttp.tapir.integ.cats.effect.CatsMonadError
import sttp.tapir.server.stub.TapirStubInterpreter

class CoreServiceSuite extends CatsEffectSuite:

  /** Answers requests with [[CoreService]], without starting a server. */
  private val backend = TapirStubInterpreter(
    SttpBackendStub[IO, Service.Capabilities](CatsMonadError[IO]),
  ).whenServerEndpointsRunLogic(CoreService.all).backend()

  test("the index page is served"):
    basicRequest
      .get(uri"http://localhost/")
      .send(backend)
      .map: response =>
        assertEquals(response.code, StatusCode.Ok)
        assert(response.body.exists(_.contains("/assets/scripts/main.js")))

  test("the client's assets are served"):
    basicRequest
      .get(uri"http://localhost/assets/scripts/main.js")
      .send(backend)
      .map: response =>
        assertEquals(response.code, StatusCode.Ok)
        assert(response.body.exists(_.nonEmpty))
