package com.example.aquacheck.model.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Contrato de la API REST del microservicio backend AquaCheck (Spring Boot 3).
 *
 * Expone los endpoints para autenticación, gestión de personal, sincronización
 * de planes, validación de reglas de seguridad en servidor y bitácoras telemétricas.
 */
interface AquaCheckApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<UserDto>

    @GET("users")
    suspend fun getUsers(): Response<List<UserDto>>

    @PUT("users/{id}")
    suspend fun updateUser(@Path("id") id: Int, @Body user: UserDto): Response<UserDto>

    @GET("plans")
    suspend fun getPlans(): Response<List<ImmersionPlanDto>>

    @POST("plans")
    suspend fun createPlan(@Body plan: ImmersionPlanDto): Response<ImmersionPlanDto>

    @PUT("plans/{id}")
    suspend fun updatePlan(@Path("id") id: Int, @Body plan: ImmersionPlanDto): Response<ImmersionPlanDto>

    @POST("checklists")
    suspend fun syncChecklistRecord(@Body record: ChecklistSyncRequestDto): Response<ChecklistSyncResponseDto>

    @POST("post-dive-logs")
    suspend fun syncPostDiveLog(@Body log: PostDiveLogDto): Response<PostDiveLogDto>

    @GET("alerts")
    suspend fun getAlerts(): Response<List<SafetyAlertDto>>

    @PUT("alerts/{id}/review")
    suspend fun reviewAlert(@Path("id") id: Int, @Body reviewDto: ReviewAlertDto): Response<SafetyAlertDto>
}
