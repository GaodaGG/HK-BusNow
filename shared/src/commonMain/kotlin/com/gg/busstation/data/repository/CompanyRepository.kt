package com.gg.busstation.data.repository

import com.gg.busstation.data.dao.CompanyDao
import com.gg.busstation.data.entity.CompanyEntity

class CompanyRepository(private val dao: CompanyDao) {
    suspend fun exists(code: String): Boolean = dao.exists(code) != null

    suspend fun insert(company: CompanyEntity) = dao.insert(company)
}
