package com.example.eventhubkampus

import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AcaraRepository {

    suspend fun getSemuaAcara(): List<Acara> = withContext(Dispatchers.IO) {
        SupabaseModule.client.from("tabel_acara")
            .select()
            .decodeList<Acara>()
    }

    suspend fun tambahAcara(acara: Acara) = withContext(Dispatchers.IO) {
        SupabaseModule.client.from("tabel_acara").insert(acara)
    }

    suspend fun perbaruiAcara(acara: Acara) = withContext(Dispatchers.IO) {
        SupabaseModule.client.from("tabel_acara").update(acara) {
            filter {
                eq("id", acara.id ?: 0L)
            }
        }
    }

    suspend fun hapusAcara(acara: Acara) = withContext(Dispatchers.IO) {
        SupabaseModule.client.from("tabel_acara").delete {
            filter {
                eq("id", acara.id ?: 0L)
            }
        }
    }
}