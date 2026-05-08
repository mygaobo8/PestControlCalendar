package com.example.pestcalendar.data.repository

import com.example.pestcalendar.model.ControlNode
import com.example.pestcalendar.model.Crop
import com.example.pestcalendar.model.Pest
import com.example.pestcalendar.model.PestType
import com.example.pestcalendar.model.SourceInfo

object SampleData {
    fun crops(): List<Crop> {
        val riceBlastSource = SourceInfo(
            id = "source-rice-blast",
            organization = "全国农业技术推广服务中心",
            url = "https://www.natesc.org.cn",
            publishedAt = "2026-03-10",
            fetchedAt = "2026-05-08",
            version = "2026.1"
        )
        val ricePlanthopperSource = SourceInfo(
            id = "source-planthopper",
            organization = "中国农业科学院",
            url = "https://www.caas.cn",
            publishedAt = "2026-02-20",
            fetchedAt = "2026-05-08",
            version = "2026.1"
        )
        val wheatRustSource = SourceInfo(
            id = "source-wheat-rust",
            organization = "国家农业信息化工程技术研究中心",
            url = "https://www.nercita.org.cn",
            publishedAt = "2026-01-18",
            fetchedAt = "2026-05-08",
            version = "2026.1"
        )

        return listOf(
            Crop(
                id = "crop-rice",
                name = "水稻",
                colorHex = 0xFF2E7D32,
                pests = listOf(
                    Pest(
                        id = "pest-rice-blast",
                        name = "稻瘟病",
                        alias = "火烧瘟",
                        scientificName = "Magnaporthe oryzae",
                        type = PestType.DISEASE,
                        summary = "水稻重要真菌性病害，苗期、分蘖期、穗期均可发生。",
                        symptoms = "叶片出现梭形病斑，穗颈受害后容易白穗。",
                        pattern = "低温高湿、偏施氮肥、品种感病时易流行。",
                        sourceInfo = riceBlastSource,
                        controlNodes = listOf(
                            ControlNode("node-1", 5, "分蘖初期", "连续阴雨，高湿田块", "加强田间监测，必要时预防施药。"),
                            ControlNode("node-2", 7, "孕穗期", "田间初见急性型病斑", "优先开展穗瘟预防，控制氮肥追加。"),
                            ControlNode("node-3", 8, "抽穗期", "预计有连续降雨", "重点防穗颈瘟，间隔期内复查。")
                        )
                    ),
                    Pest(
                        id = "pest-planthopper",
                        name = "稻飞虱",
                        alias = "褐飞虱",
                        scientificName = "Nilaparvata lugens",
                        type = PestType.INSECT,
                        summary = "迁飞性害虫，严重时可导致成片倒伏或穿顶。",
                        symptoms = "群集于稻丛基部吸汁，叶色发黄，后期成片枯死。",
                        pattern = "高温高湿、群体郁闭、迁飞虫源充足时暴发。",
                        sourceInfo = ricePlanthopperSource,
                        controlNodes = listOf(
                            ControlNode("node-4", 6, "分蘖盛期", "百丛虫量达到预警值", "及时调查虫口密度，保护天敌。"),
                            ControlNode("node-5", 7, "拔节期", "若虫比例高", "抓住低龄若虫期开展统防统治。")
                        )
                    )
                )
            ),
            Crop(
                id = "crop-wheat",
                name = "小麦",
                colorHex = 0xFFC49A3A,
                pests = listOf(
                    Pest(
                        id = "pest-wheat-rust",
                        name = "小麦条锈病",
                        alias = "黄疸病",
                        scientificName = "Puccinia striiformis",
                        type = PestType.DISEASE,
                        summary = "小麦常见流行性病害，适温高湿条件下传播快。",
                        symptoms = "叶片出现黄色条状孢子堆，后期影响灌浆。",
                        pattern = "春季温凉多雨、感病品种种植面积大时易扩展。",
                        sourceInfo = wheatRustSource,
                        controlNodes = listOf(
                            ControlNode("node-6", 3, "返青期", "病叶率上升", "开展普查，拔除中心病株。"),
                            ControlNode("node-7", 4, "拔节期", "病点扩展明显", "依据预测预报开展药剂防控。")
                        )
                    )
                )
            )
        )
    }
}
