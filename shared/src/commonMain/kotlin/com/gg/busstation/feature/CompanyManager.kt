package com.gg.busstation.feature

import com.gg.busstation.data.entity.CompanyEntity
import com.gg.busstation.data.repository.CompanyRepository
import com.gg.busstation.feature.co.CTB
import com.gg.busstation.feature.co.Company
import com.gg.busstation.feature.co.KMB
import com.gg.busstation.feature.co.KMBCTB
import com.gg.busstation.feature.co.KMBNWFB
import com.gg.busstation.feature.co.LWB
import com.gg.busstation.feature.co.LWBCTB
import com.gg.busstation.feature.co.NWFB

object CompanyManager {
    private val companyCache = mutableMapOf<String, Company>()

    fun getCompanyInstance(companyCode: String): Company? {
        companyCache[companyCode]?.let { return it }
        val instance = when (companyCode) {
            CompanyEnum.KMB.code -> KMB()
            CompanyEnum.CTB.code -> CTB()
            CompanyEnum.NWFB.code -> NWFB()
            CompanyEnum.LWB.code -> LWB()
            CompanyEnum.KMB_CTB.code -> KMBCTB()
            CompanyEnum.KMB_NWFB.code -> KMBNWFB()
            CompanyEnum.LWB_CTB.code -> LWBCTB()
            else -> null
        }
        instance?.let { companyCache[companyCode] = it }
        return instance
    }

    fun getCompanyByCode(code: String): CompanyEnum {
        return CompanyEnum.entries.find { it.code == code } ?: CompanyEnum.NLB
    }

    suspend fun saveCompanies(companyRepository: CompanyRepository) {
        var count = 0
        CompanyEnum.entries.forEach {
            companyRepository.insert(it.toEntity())
            count++
        }
        println("[CompanyManager] inserted $count companies")
    }

    enum class CompanyEnum(
        val code: String,
        val nameTC: String,
        val nameSC: String,
        val nameEN: String
    ) {
        CTB("CTB", "城巴", "城巴", "City Bus"),
        KMB("KMB", "九巴", "九巴", "Kowloon Motor Bus"),
        NWFB("NWFB", "新巴", "新巴", "New World First Bus"),
        LWB("LWB", "龍運巴士", "龙运巴士", "Long Win Bus"),
        NLB("NLB", "新大嶼山巴士", "新大屿山巴士", "New Lantao Bus"),
        KMB_CTB("KMB+CTB", "九巴/城巴", "九巴/城巴", "Joint Operation of KMB & CTB"),
        KMB_NWFB("KMB+NWFB", "九巴/新巴", "九巴/新巴", "Joint Operation of KMB & NWFB"),
        LWB_CTB("LWB+CTB", "龍運/城巴", "龙运/城巴", "Joint Operation of LWB & CTB"),
        PI("PI", "馬灣巴士", "马湾巴士", "Ma Wan Bus"),
        DB("DB", "愉景灣巴士", "愉景湾巴士", "Discovery Bay Bus"),
        XB("XB", "落馬洲/皇崗過境巴士", "落马洲/皇岗过境巴士", "LMC Cross Boundary Coach"),
        LRTFeeder("LRTFeeder", "港鐵巴士", "港铁巴士", "Mass Transit Railway Feeder Bus"),
        GMB("GMB", "專線小巴", "专线小巴", "Green Minibus"),
        FERRY("FERRY", "渡輪", "渡轮", "Ferry"),
        PTRAM("PTRAM", "山頂纜車", "山顶缆车", "Peak Tram"),
        TRAM("TRAM", "電車", "电车", "Tram");

        fun getName(language: String): String {
            return when (language) {
                "en" -> nameEN
                "zh_HK" -> nameTC
                else -> nameSC
            }
        }

        fun toEntity(): CompanyEntity {
            return CompanyEntity(code, nameTC, nameSC, nameEN)
        }
    }
}
