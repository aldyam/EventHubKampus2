package com.example.eventhubkampus

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.serializer.KotlinXSerializer
import io.github.jan.supabase.storage.Storage
import kotlinx.serialization.json.Json

object SupabaseModule {
    // PERBAIKAN 1: Menambahkan huruf 'b' yang hilang
    private const val SUPABASE_URL = "https://bvzijkzfzbttdkfepwct.supabase.co"

    // PERBAIKAN 2: Mengganti 'e' kecil menjadi 'E' besar di akhir
    private const val SUPABASE_KEY = "sb_publishable_TJDYUo_1ZvZJUp-yVMHlNQ_1jjHdEAC"

    val client = createSupabaseClient(SUPABASE_URL, SUPABASE_KEY) {

        // Konfigurasi JSON agar ID 'null' tidak dikirim
        install(Postgrest) {
            serializer = KotlinXSerializer(Json {
                ignoreUnknownKeys = true
                explicitNulls = false
            })
        }

        install(Storage)

        // Kita tidak perlu menulis engine manual, Ktor akan pakai OkHttp otomatis
    }
}