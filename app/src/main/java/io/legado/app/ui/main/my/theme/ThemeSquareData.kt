package io.legado.app.ui.main.my.theme

import io.legado.app.help.config.ThemeConfig

/**
 * [HOME-MOD] 主题广场内置主题数据。
 *
 * 数据来源（全部是真实存在、可直接应用的配色，不是编造的下载站）：
 * 1. 28 个「小老弟」自创主题：~/workspace/your_files/legado-xiaolaodi-themes.json
 *    （动漫配色 + 花里胡哨配色，2026-12-02 交付给用户的文件，原样照搬颜色值）
 * 2. 4 个 AOAOSTAR 主题：~/workspace/your_files/legado-themes.json
 *    （微信阅读 日间/夜间、厚墨 日间/夜间，取自 legado.aoaostar.com 直链，原样照搬）
 * 3. 2 个新增水墨主题：为填满「水墨主题」分类新写的配色，作者同样是小老弟。
 *
 * 分类：动漫主题 / 高仿主题 / 国风主题 / 简洁主题 / 水墨主题（和录屏里的分类一致）。
 * 高仿主题 = 高仿其他阅读 App 的配色（微信阅读、厚墨），所以 AOAOSTAR 的 4 个放在这里。
 */
object ThemeSquareData {

    const val CAT_ALL = "all"
    const val CAT_ANIME = "anime"
    const val CAT_FAKE = "fake"
    const val CAT_CHINESE = "chinese"
    const val CAT_SIMPLE = "simple"
    const val CAT_INK = "ink"

    data class SquareTheme(
        val name: String,
        val isNightTheme: Boolean,
        val primaryColor: String,
        val accentColor: String,
        val backgroundColor: String,
        val bottomBackground: String,
        val category: String,
        val author: String,
        val version: String,
        val update: String,
        val intro: String
    ) {
        fun toConfig() = ThemeConfig.Config(
            themeName = name,
            isNightTheme = isNightTheme,
            primaryColor = primaryColor,
            accentColor = accentColor,
            backgroundColor = backgroundColor,
            bottomBackground = bottomBackground
        )
    }

    val all: List<SquareTheme> = listOf(
        // ---------- 动漫主题（19）----------
        SquareTheme("初音未来·葱绿", false, "#fff0faf7", "#ff39c5bb", "#fff0faf7", "#ffffffff", CAT_ANIME, "小老弟", "v1", "2026-12-02", "初音未来葱绿配色，清新护眼。"),
        SquareTheme("初音未来·深夜", true, "#ff0d1b1e", "#ff39c5bb", "#ff0d1b1e", "#ff12262a", CAT_ANIME, "小老弟", "v1", "2026-12-02", "深夜里的葱绿，暗色底配亮青色点缀。"),
        SquareTheme("火影·木叶橙", false, "#fffff6e8", "#ffff6b35", "#fffff6e8", "#ffffffff", CAT_ANIME, "小老弟", "v1", "2026-12-02", "木叶橙，暖底配鸣人橙，元气满满。"),
        SquareTheme("火影·晓之夜", true, "#ff1a1218", "#ffde2f3c", "#ff1a1218", "#ff241a20", CAT_ANIME, "小老弟", "v1", "2026-12-02", "晓组织红云配色，暗底配晓红。"),
        SquareTheme("海贼·草帽红", false, "#fffff3e0", "#ffe8342e", "#fffff3e0", "#ffffffff", CAT_ANIME, "小老弟", "v1", "2026-12-02", "草帽红配暖底，像阳光下的甲板。"),
        SquareTheme("海贼·新世界", true, "#ff0f1a2e", "#ff4fc3f7", "#ff0f1a2e", "#ff16233d", CAT_ANIME, "小老弟", "v1", "2026-12-02", "深海夜蓝配浅蓝，像新世界的海。"),
        SquareTheme("鬼灭·水之呼吸", false, "#ffeef6ff", "#ff2e86de", "#ffeef6ff", "#ffffffff", CAT_ANIME, "小老弟", "v1", "2026-12-02", "水之呼吸的蓝，清爽干净。"),
        SquareTheme("鬼灭·无限城", true, "#ff14101f", "#ff9b59b6", "#ff14101f", "#ff1d1829", CAT_ANIME, "小老弟", "v1", "2026-12-02", "无限城暗紫，神秘又耐看。"),
        SquareTheme("哆啦A梦·蓝胖子", false, "#ffe3f2fd", "#ff1e88e5", "#ffe3f2fd", "#ffffffff", CAT_ANIME, "小老弟", "v1", "2026-12-02", "蓝胖子蓝，百看不厌的经典。"),
        SquareTheme("哆啦A梦·午夜铃铛", true, "#ff0d1b2e", "#ffffd54f", "#ff0d1b2e", "#ff13273f", CAT_ANIME, "小老弟", "v1", "2026-12-02", "午夜深蓝配铃铛黄，亮眼不刺眼。"),
        SquareTheme("樱花·花见", false, "#fffff0f5", "#ffef7fa0", "#fffff0f5", "#ffffffff", CAT_ANIME, "小老弟", "v1", "2026-12-02", "樱花粉，温柔的花见配色。"),
        SquareTheme("樱花·夜樱", true, "#ff241a26", "#ffff9ebb", "#ff241a26", "#ff2f2231", CAT_ANIME, "小老弟", "v1", "2026-12-02", "夜樱粉，暗底上的樱花。"),
        SquareTheme("间谍过家家·阿尼亚粉", false, "#ffffeef2", "#ffff6f91", "#ffffeef2", "#ffffffff", CAT_ANIME, "小老弟", "v1", "2026-12-02", "阿尼亚粉，活泼的粉色。"),
        SquareTheme("芙莉莲·花田", false, "#fff2f7ee", "#ff7fb069", "#fff2f7ee", "#ffffffff", CAT_ANIME, "小老弟", "v1", "2026-12-02", "花田绿，像芙莉莲路过的草地。"),
        SquareTheme("EVA·初号机", true, "#ff160f24", "#ff7b2ff7", "#ff160f24", "#ff1e1433", CAT_ANIME, "小老弟", "v1", "2026-12-02", "初号机紫绿，机甲感拉满。"),
        SquareTheme("柯南·真相蓝", false, "#ffeaf3fb", "#ff1565c0", "#ffeaf3fb", "#ffffffff", CAT_ANIME, "小老弟", "v1", "2026-12-02", "真相蓝，冷静的侦探配色。"),
        SquareTheme("赛博朋克·霓虹", true, "#ff0d0d1a", "#ff00f0ff", "#ff0d0d1a", "#ff12122b", CAT_ANIME, "小老弟", "v1", "2026-12-02", "霓虹青，赛博味最浓的一款。"),
        SquareTheme("赛博朋克·霓虹粉", true, "#ff150a1e", "#ffff2d95", "#ff150a1e", "#ff1f0f2b", CAT_ANIME, "小老弟", "v1", "2026-12-02", "霓虹粉，夜店风的亮粉。"),
        SquareTheme("星空·银河", true, "#ff0b1026", "#ff7c6cff", "#ff0b1026", "#ff111838", CAT_ANIME, "小老弟", "v1", "2026-12-02", "银河紫，抬头就是星空。"),
        // ---------- 高仿主题（4，AOAOSTAR）----------
        SquareTheme("微信阅读 - 日间", false, "#fff4f5f7", "#ff3897f1", "#fff4f5f7", "#ffffffff", CAT_FAKE, "AOAOSTAR", "v1", "2026-12-02", "高仿微信阅读日间配色。"),
        SquareTheme("微信阅读 - 夜间", true, "#ff000000", "#ff3897f1", "#ff000000", "#ff1a1a1a", CAT_FAKE, "AOAOSTAR", "v1", "2026-12-02", "高仿微信阅读夜间配色。"),
        SquareTheme("厚墨 - 日间", false, "#fff9f2e8", "#ff404048", "#fff9f2e8", "#fff9f2e8", CAT_FAKE, "AOAOSTAR", "v1", "2026-12-02", "高仿厚墨日间，宣纸暖黄。"),
        SquareTheme("厚墨 - 夜间", true, "#ff333949", "#ff00bbca", "#ff333949", "#ff333949", CAT_FAKE, "AOAOSTAR", "v1", "2026-12-02", "高仿厚墨夜间，青灰配青色。"),
        // ---------- 国风主题（4）----------
        SquareTheme("曜黑·鎏金", true, "#ff111111", "#ffffc107", "#ff111111", "#ff1a1a1a", CAT_CHINESE, "小老弟", "v1", "2026-12-02", "曜黑底配鎏金，贵气。"),
        SquareTheme("沙漠·落日", false, "#fffff1e0", "#ffff7043", "#fffff1e0", "#ffffffff", CAT_CHINESE, "小老弟", "v1", "2026-12-02", "落日橙，像大漠黄昏。"),
        SquareTheme("森林·苔藓", false, "#ffedf5e9", "#ff43a047", "#ffedf5e9", "#ffffffff", CAT_CHINESE, "小老弟", "v1", "2026-12-02", "苔藓绿，山林里的青绿。"),
        SquareTheme("薄荷·清新", false, "#ffe8f8f3", "#ff26a69a", "#ffe8f8f3", "#ffffffff", CAT_CHINESE, "小老弟", "v1", "2026-12-02", "薄荷绿，清凉干净。"),
        // ---------- 简洁主题（5）----------
        SquareTheme("海洋·深蓝", false, "#ffe6f4fa", "#ff0288d1", "#ffe6f4fa", "#ffffffff", CAT_SIMPLE, "小老弟", "v1", "2026-12-02", "海水蓝，简洁耐看。"),
        SquareTheme("葡萄·紫", false, "#fff3e8fd", "#ff8e24aa", "#fff3e8fd", "#ffffffff", CAT_SIMPLE, "小老弟", "v1", "2026-12-02", "葡萄紫，淡雅。"),
        SquareTheme("蜜桃·粉", false, "#ffffeee8", "#ffff8a65", "#ffffeee8", "#ffffffff", CAT_SIMPLE, "小老弟", "v1", "2026-12-02", "蜜桃粉，软软的。"),
        SquareTheme("薰衣草·紫", false, "#fff3eafb", "#ff9c7ede", "#fff3eafb", "#ffffffff", CAT_SIMPLE, "小老弟", "v1", "2026-12-02", "薰衣草紫，淡淡的香。"),
        SquareTheme("极光·绿", true, "#ff0a1f1c", "#ff00e676", "#ff0a1f1c", "#ff0e2a26", CAT_SIMPLE, "小老弟", "v1", "2026-12-02", "极光绿，暗夜里的一抹亮。"),
        // ---------- 水墨主题（2，新写，补分类）----------
        SquareTheme("水墨·青山", false, "#fff2f4ef", "#ff4a6b5d", "#fff2f4ef", "#ffffffff", CAT_INK, "小老弟", "v1", "2026-12-02", "水墨青山，淡墨配青绿。"),
        SquareTheme("水墨·夜山", true, "#ff1a1f1e", "#ff8fa89a", "#ff1a1f1e", "#ff232a29", CAT_INK, "小老弟", "v1", "2026-12-02", "水墨夜山，暗墨配月白。")
    )

    /** 分类名（和录屏一致） */
    val categories: List<Pair<String, String>> = listOf(
        CAT_ALL to "全部",
        CAT_ANIME to "动漫主题",
        CAT_FAKE to "高仿主题",
        CAT_CHINESE to "国风主题",
        CAT_SIMPLE to "简洁主题",
        CAT_INK to "水墨主题"
    )

    fun categoryName(category: String): String =
        categories.firstOrNull { it.first == category }?.second ?: "全部"

    fun byCategory(category: String): List<SquareTheme> =
        if (category == CAT_ALL) all else all.filter { it.category == category }

    fun byName(name: String): SquareTheme? = all.firstOrNull { it.name == name }

    /** 已导入的主题（用户从网络导入后存在 ThemeConfig.configList 里，不在内置列表里） */
    fun importedExtras(): List<SquareTheme> {
        val bundled = all.map { it.name }.toSet()
        return ThemeConfig.configList
            .filter { it.themeName !in bundled }
            .map {
                SquareTheme(
                    name = it.themeName,
                    isNightTheme = it.isNightTheme,
                    primaryColor = it.primaryColor,
                    accentColor = it.accentColor,
                    backgroundColor = it.backgroundColor,
                    bottomBackground = it.bottomBackground,
                    category = CAT_ALL,
                    author = "导入",
                    version = "v1",
                    update = "2026-12-02",
                    intro = "从网络导入的主题。"
                )
            }
    }
}
