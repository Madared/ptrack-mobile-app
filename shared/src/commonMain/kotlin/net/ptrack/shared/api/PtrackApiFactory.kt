package net.ptrack.shared.api

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import net.ptrack.shared.model.ContractJson

/**
 * Real HTTP wiring: installs the tolerant [ContractJson] for content negotiation and
 * takes the platform [engine] as a parameter, keeping `commonMain` engine-free (AD-9,
 * STYLE.md §1) — the app's composition root supplies the Android/iOS engine, jvmTest a
 * JVM engine. Call sites only ever see the [PtrackApi] interface.
 */
fun ptrackApi(engine: HttpClientEngine, baseUrl: String = ApiConfig.DEV_BASE_URL): PtrackApi =
    HttpPtrackApi(client(engine), baseUrl)

/**
 * Mock wiring: the same [HttpPtrackApi] over the fixture-backed multiplatform mock engine
 * (the single build-config flag for demos/tests — see `MockFixtures`). [failWith] pins
 * every response to a contract §3 failure so error states can be developed without a
 * running backend; call-site code is unchanged either way.
 */
fun ptrackMockApi(baseUrl: String = ApiConfig.DEV_BASE_URL, failWith: MockFailure? = null): PtrackApi =
    HttpPtrackApi(client(ptrackMockEngine(failWith)), baseUrl)

/** Client with content negotiation over the single tolerant `ContractJson` configuration. */
private fun client(engine: HttpClientEngine): HttpClient =
    HttpClient(engine) { install(ContentNegotiation) { json(ContractJson) } }
