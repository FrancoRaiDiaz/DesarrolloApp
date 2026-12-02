package com.example.sqlite

import com.example.sqlite.data.model.Post
import com.example.sqlite.data.model.TrasladoRemoto
import com.example.sqlite.data.remote.TrasladoApiService
import com.example.sqlite.data.repositorio.TrasladoRemotoRepository
import com.example.sqlite.data.remote.ApiService
import com.example.sqlite.data.repositorio.PostRepository
import com.example.sqlite.domain.ValidadorTraslado
import com.example.sqlite.ui.viewmodel.PostViewModel
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class TeqRutaUnitTests : StringSpec({

    val testDispatcher = StandardTestDispatcher()

    beforeTest {
        Dispatchers.setMain(testDispatcher)
    }

    afterTest {
        Dispatchers.resetMain()
    }

    // PRUEBA 1: GET desde el Repositorio con MockK
    "1. PostRepository getPosts() debe retornar la lista de avisos simulada" {
        val fakePosts = listOf(
            Post(userId = 1, id = 1, title = "Ruta 160 habilitada", body = "Tránsito normal"),
            Post(userId = 1, id = 2, title = "Peaje Chivilingo", body = "Tarifa actualizada")
        )
        val mockApi = mockk<ApiService>()
        coEvery { mockApi.getPosts() } returns fakePosts

        val repo = PostRepository(api = mockApi)

        runTest(testDispatcher) {
            val resultado = repo.getPosts()
            resultado shouldContainExactly fakePosts
        }
    }

    // PRUEBA 2: POST desde el Repositorio con MockK
    "2. PostRepository crearPost() debe enviar el registro a la API y retornarlo" {
        val nuevoPost = Post(userId = 1, id = 101, title = "Traslado #1", body = "Hospital Higueras")
        val mockApi = mockk<ApiService>()
        coEvery { mockApi.crearPost(nuevoPost) } returns nuevoPost

        val repo = PostRepository(api = mockApi)

        runTest(testDispatcher) {
            val creado = repo.crearPost(nuevoPost)
            creado shouldBe nuevoPost
            coVerify(exactly = 1) { mockApi.crearPost(nuevoPost) }
        }
    }

    // PRUEBA 3: ViewModel actualiza StateFlow correctamente
    "3. PostViewModel fetchPosts() debe llenar postList con los datos de la API" {
        val fakePosts = listOf(
            Post(userId = 2, id = 10, title = "Aviso Base Central", body = "Revisar odómetro")
        )
        val mockRepo = mockk<PostRepository>()
        coEvery { mockRepo.getPosts() } returns fakePosts

        val viewModel = PostViewModel(repository = mockRepo)

        runTest(testDispatcher) {
            viewModel.fetchPosts()
            advanceUntilIdle()

            viewModel.postList.value shouldContainExactly fakePosts
            viewModel.errorMensaje.value shouldBe null
        }
    }

    // PRUEBA 4: ViewModel maneja error de conexión (Offline-First)
    "4. PostViewModel fetchPosts() debe capturar errores de red sin cerrar la app" {
        val mockRepo = mockk<PostRepository>()
        coEvery { mockRepo.getPosts() } throws RuntimeException("Sin conexión a internet")

        val viewModel = PostViewModel(repository = mockRepo)

        runTest(testDispatcher) {
            viewModel.fetchPosts()
            advanceUntilIdle()

            viewModel.postList.value shouldBe emptyList()
            viewModel.errorMensaje.value shouldContain "Sin conexión a internet"
        }
    }

    // PRUEBA 5: Reglas de negocio de TeqRuta (Odómetro y Peajes)
    "5. ValidadorTraslado debe validar odómetro final mayor o igual al inicial y sumar peajes" {
        ValidadorTraslado.esKilometrajeValido(kmInicio = 1500.0, kmFinal = 1400.0) shouldBe false
        ValidadorTraslado.esKilometrajeValido(kmInicio = 1500.0, kmFinal = 1545.0) shouldBe true
        ValidadorTraslado.calcularDistancia(kmInicio = 1500.0, kmFinal = 1545.0) shouldBe 45.0
        ValidadorTraslado.calcularTotalPeajes(listOf(2500.0, 1800.0, -100.0)) shouldBe 4300.0
    }


})
