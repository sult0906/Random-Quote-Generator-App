package com.testai.randomquotegenerator

import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar
import java.util.Random

class MainActivity : AppCompatActivity() {

    private data class Quote(
        val id: Int,
        val content: String,
        val author: String,
        val category: String
    )

    private data class ThemeOption(
        val name: String,
        val background: Int,
        val panelSoft: Int,
        val accent: Int,
        val accentLight: Int,
        val accentDark: Int,
        val selectionSurface: Int
    )

    private enum class Tab {
        HOME, SEARCH, FAVORITES, PROFILE
    }

    private val quotes = listOf(
        Quote(1, "成功在于坚持。", "爱因斯坦", "励志"),
        Quote(2, "人生就像骑自行车，要保持平衡，就得不断前进。", "爱因斯坦", "励志"),
        Quote(3, "生活不是等待暴风雨过去，而是学会在雨中跳舞。", "维维安·格林", "哲理"),
        Quote(4, "你的时间有限，不要浪费时间活在别人的人生里。", "史蒂夫·乔布斯", "励志"),
        Quote(5, "世界上只有一种真正的英雄主义，那就是认清生活的真相后依然热爱生活。", "罗曼·罗兰", "哲理"),
        Quote(6, "知识就是力量。", "培根", "哲理"),
        Quote(7, "行百里者半九十。", "《战国策》", "励志"),
        Quote(8, "不要因为走得太远，而忘记为什么出发。", "初心", "哲理"),
        Quote(9, "未来属于那些相信梦想之美好的人。", "埃莉诺·罗斯福", "励志"),
        Quote(10, "幽默是生活给认真之人的一枚糖。", "佚名", "幽默"),
        Quote(11, "如果计划赶不上变化，那就先给变化排个期。", "佚名", "幽默"),
        Quote(12, "真正的陪伴，是让沉默也有温度。", "泰戈尔", "爱情"),
        Quote(13, "最好的关系，是彼此靠近，也各自生长。", "纪伯伦", "爱情"),
        Quote(14, "读书越多，越能听见自己的判断。", "培根", "学习"),
        Quote(15, "沟通不是证明自己对，而是一起把事情做成。", "佚名", "职场")
    )

    private val categories by lazy { listOf("全部", "励志", "哲理", "幽默", "爱情", "学习", "职场") }
    private val authors by lazy { listOf("全部作者") + quotes.map { it.author }.distinct().sorted() }
    private val random = Random()

    private val themeOptions = listOf(
        ThemeOption("暖橙", 0xFFFCF6EF.toInt(), 0xFFF6EFEB.toInt(), 0xFFD9954B.toInt(), 0xFFE2A45C.toInt(), 0xFFC17625.toInt(), 0xFFFFF3E7.toInt()),
        ThemeOption("青绿", 0xFFF1FAF8.toInt(), 0xFFEAF5F2.toInt(), 0xFF3BA889.toInt(), 0xFF5CC2A3.toInt(), 0xFF19806B.toInt(), 0xFFE6F6F2.toInt()),
        ThemeOption("静蓝", 0xFFF3F6FC.toInt(), 0xFFEFF3FA.toInt(), 0xFF5C7DB8.toInt(), 0xFF7D99CC.toInt(), 0xFF3F5F9E.toInt(), 0xFFEAF0FB.toInt())
    )
    private val fontLabels = listOf("小", "标准", "大")

    private lateinit var preferences: SharedPreferences
    private lateinit var contentFrame: FrameLayout
    private lateinit var bottomNav: LinearLayout

    private var currentTab = Tab.HOME
    private var currentIndex = 0
    private var selectedHomeCategory = "励志"
    private var searchKeyword = ""
    private var searchCategory = "全部"
    private var searchAuthor = "全部作者"
    private var editFavorites = false
    private var showSettingsPage = false
    private var fontScaleIndex = 1
    private var selectedThemeIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        preferences = getSharedPreferences("quote_generator_ui", MODE_PRIVATE)

        currentIndex = savedInstanceState?.getInt(KEY_INDEX)
            ?: preferences.getInt(KEY_INDEX, 0).coerceIn(quotes.indices)
        currentTab = savedInstanceState?.getString(KEY_TAB)?.let {
            runCatching { Tab.valueOf(it) }.getOrNull()
        } ?: Tab.HOME
        selectedHomeCategory = savedInstanceState?.getString(KEY_HOME_CATEGORY) ?: "励志"
        searchKeyword = savedInstanceState?.getString(KEY_SEARCH_KEYWORD).orEmpty()
        searchCategory = savedInstanceState?.getString(KEY_SEARCH_CATEGORY) ?: "全部"
        searchAuthor = savedInstanceState?.getString(KEY_SEARCH_AUTHOR) ?: "全部作者"
        editFavorites = savedInstanceState?.getBoolean(KEY_EDIT_FAVORITES) ?: false
        showSettingsPage = savedInstanceState?.getBoolean(KEY_SHOW_SETTINGS) ?: false
        fontScaleIndex = (savedInstanceState?.getInt(KEY_FONT_SCALE)
            ?: preferences.getInt(KEY_FONT_SCALE, 1)).coerceIn(fontLabels.indices)
        selectedThemeIndex = (savedInstanceState?.getInt(KEY_THEME_INDEX)
            ?: preferences.getInt(KEY_THEME_INDEX, 0)).coerceIn(themeOptions.indices)

        window.statusBarColor = appBackground()
        window.navigationBarColor = Color.WHITE
        buildShell()
        renderCurrentTab()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(KEY_INDEX, currentIndex)
        outState.putString(KEY_TAB, currentTab.name)
        outState.putString(KEY_HOME_CATEGORY, selectedHomeCategory)
        outState.putString(KEY_SEARCH_KEYWORD, searchKeyword)
        outState.putString(KEY_SEARCH_CATEGORY, searchCategory)
        outState.putString(KEY_SEARCH_AUTHOR, searchAuthor)
        outState.putBoolean(KEY_EDIT_FAVORITES, editFavorites)
        outState.putBoolean(KEY_SHOW_SETTINGS, showSettingsPage)
        outState.putInt(KEY_FONT_SCALE, fontScaleIndex)
        outState.putInt(KEY_THEME_INDEX, selectedThemeIndex)
        super.onSaveInstanceState(outState)
    }

    private fun buildShell() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(appBackground())
        }

        contentFrame = FrameLayout(this)
        bottomNav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(8), dp(8), dp(8))
            background = roundedRect(Color.WHITE, dp(22), COLOR_BORDER)
            elevation = dp(8).toFloat()
        }

        root.addView(contentFrame, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0,
            1f
        ))
        root.addView(bottomNav, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(86)
        ))
        setContentView(root)
    }

    private fun renderCurrentTab() {
        contentFrame.removeAllViews()
        when (currentTab) {
            Tab.HOME -> renderHome()
            Tab.SEARCH -> renderSearch()
            Tab.FAVORITES -> renderFavorites()
            Tab.PROFILE -> if (showSettingsPage) renderSettings() else renderProfile()
        }
        contentFrame.setBackgroundColor(appBackground())
        renderBottomNav()
    }

    private fun renderBottomNav() {
        bottomNav.removeAllViews()
        addNavItem(Tab.HOME, "⌂", "首页")
        addNavItem(Tab.SEARCH, "⌕", "搜索")
        addNavItem(Tab.FAVORITES, "♡", "收藏")
        addNavItem(Tab.PROFILE, "♙", "我的")
    }

    private fun addNavItem(tab: Tab, icon: String, label: String) {
        val active = currentTab == tab
        val item = TextView(this).apply {
            text = "$icon\n$label"
            gravity = Gravity.CENTER
            textSize = 12f
            setLineSpacing(dp(2).toFloat(), 1.0f)
            setTextColor(if (active) accentDark() else COLOR_MUTED)
            setTypeface(Typeface.DEFAULT, if (active) Typeface.BOLD else Typeface.NORMAL)
            background = if (active) roundedRect(selectionSurface(), dp(18), Color.TRANSPARENT) else null
            setOnClickListener {
                showSettingsPage = false
                currentTab = tab
                renderCurrentTab()
            }
        }
        bottomNav.addView(item, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply {
            setMargins(dp(4), 0, dp(4), 0)
        })
    }

    private fun renderHome() {
        ensureCurrentQuoteMatchesHomeCategory()
        val body = scrollBody(dp(22), dp(18), dp(22), dp(24))
        val quote = currentQuote()

        body.addView(TextView(this).apply {
            text = "♛"
            textSize = 25f
            gravity = Gravity.END
            setTextColor(accent())
        })
        body.addView(titleText("随机名言生成器", 29f).apply {
            gravity = Gravity.CENTER
        })
        body.addView(normalText("每日一句，点亮灵感", 15f, COLOR_SECONDARY).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(6), 0, dp(24))
        })

        val quoteCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(22), dp(20), dp(22), dp(20))
            background = layeredCardBackground()
            elevation = dp(4).toFloat()
        }
        quoteCard.addView(TextView(this).apply {
            text = "“"
            textSize = 48f
            setTextColor(0xFFE8C9A8.toInt())
            gravity = Gravity.START
        })
        quoteCard.addView(titleText(quote.content, 27f).apply {
            gravity = Gravity.CENTER
            setLineSpacing(dp(7).toFloat(), 1.0f)
            setPadding(0, dp(18), 0, dp(10))
        })
        quoteCard.addView(normalText("—— ${quote.author}", 16f, COLOR_SECONDARY).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(24))
        })
        quoteCard.addView(normalText("${quote.category}  ·  ${currentIndex + 1}/${quotes.size}", 13f, accentDark()).apply {
            gravity = Gravity.CENTER
        })
        body.addView(quoteCard, matchWrap(top = 4, bottom = 12, height = dp(282)))

        body.addView(dotIndicator())

        body.addView(rowHeader("选择分类", "全部  ›"), matchWrap(top = 22))
        body.addView(categoryChips(categories.filter { it != "全部" }, selectedHomeCategory) { category ->
            selectedHomeCategory = category
            showQuote(firstQuoteForCategory(category))
        }, matchWrap(top = 12))

        body.addView(primaryButton("⇄  生成名言") {
            showQuote(randomQuote(selectedHomeCategory))
            addGeneratedCount()
        }, matchWrap(top = 18, height = dp(56)))

        body.addView(outlineButton("下一句  ›") {
            showQuote(nextQuoteInCategory(selectedHomeCategory))
            addGeneratedCount()
        }, matchWrap(top = 12, height = dp(54)))

        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        actionRow.addView(outlineButton(if (isFavorite(quote)) "♥  已收藏" else "♡  收藏") {
            toggleFavorite(quote)
            renderCurrentTab()
        }, LinearLayout.LayoutParams(0, dp(54), 1f).apply { setMargins(0, 0, dp(8), 0) })
        actionRow.addView(outlineButton("⌯  分享") {
            shareQuote(quote)
        }, LinearLayout.LayoutParams(0, dp(54), 1f).apply { setMargins(dp(8), 0, 0, 0) })
        body.addView(actionRow, matchWrap(top = 16))
    }

    private fun renderSearch() {
        val body = scrollBody(dp(16), dp(18), dp(16), dp(24))
        body.addView(topTitle("搜索名言", showBack = true))

        val searchBox = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), 0, dp(6), 0)
            background = roundedRect(panelSoft(), dp(14), Color.TRANSPARENT)
        }
        val input = EditText(this).apply {
            setText(searchKeyword)
            hint = "输入关键词或作者"
            setHintTextColor(COLOR_MUTED)
            setTextColor(COLOR_TEXT)
            textSize = 14f
            setSingleLine(true)
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            background = null
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    searchKeyword = text.toString().trim()
                    renderCurrentTab()
                    true
                } else {
                    false
                }
            }
        }
        searchBox.addView(normalText("⌕", 24f, COLOR_MUTED), LinearLayout.LayoutParams(dp(28), LinearLayout.LayoutParams.WRAP_CONTENT))
        searchBox.addView(input, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        searchBox.addView(smallTextButton("搜索") {
            searchKeyword = input.text.toString().trim()
            renderCurrentTab()
        })
        body.addView(searchBox, matchWrap(top = 14, height = dp(52)))

        body.addView(categoryChips(listOf("全部") + categories.filter { it != "全部" }, searchCategory) { category ->
            searchCategory = category
            renderCurrentTab()
        }, matchWrap(top = 12))
        body.addView(authorChips(), matchWrap(top = 10))

        val results = searchResults()
        if (results.isEmpty()) {
            body.addView(emptyState("没有找到相关名言", "换个关键词或分类试试"), matchWrap(top = 28))
        } else {
            results.forEach { quote ->
                body.addView(quoteListCard(quote, showDelete = false), matchWrap(top = 12))
            }
        }
    }

    private fun renderFavorites() {
        val body = scrollBody(dp(16), dp(18), dp(16), dp(24))
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(normalText("‹", 30f, COLOR_TEXT), LinearLayout.LayoutParams(dp(40), LinearLayout.LayoutParams.WRAP_CONTENT))
        header.addView(titleText("我的收藏", 21f).apply { gravity = Gravity.CENTER }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(smallTextButton(if (editFavorites) "完成" else "编辑") {
            editFavorites = !editFavorites
            renderCurrentTab()
        }, LinearLayout.LayoutParams(dp(58), dp(38)))
        body.addView(header)

        val favorites = favoriteQuotes()
        if (favorites.isEmpty()) {
            body.addView(emptyState("还没有收藏", "看到喜欢的名言就点一下收藏吧"), matchWrap(top = 120))
            return
        }

        favorites.forEach { quote ->
            body.addView(quoteListCard(quote, showDelete = editFavorites), matchWrap(top = 12))
        }

        body.addView(emptyState("没有更多收藏了~", "继续发现更多名言吧"), matchWrap(top = 20))
    }

    private fun renderProfile() {
        val body = scrollBody(dp(16), dp(18), dp(16), dp(24))
        val profile = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(18), dp(16), dp(18))
            background = gradientRounded(0xFFFFF4E5.toInt(), Color.WHITE, dp(24))
        }
        profile.addView(TextView(this).apply {
            text = "☻"
            textSize = 38f
            gravity = Gravity.CENTER
            setTextColor(0xFF9C6332.toInt())
            background = roundedRect(0xFFFFDDC3.toInt(), dp(32), 0xFFF1C9A7.toInt())
        }, LinearLayout.LayoutParams(dp(64), dp(64)).apply { setMargins(0, 0, dp(14), 0) })
        val profileText = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val nameRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        nameRow.addView(titleText("清晨的阳光", 20f))
        nameRow.addView(TextView(this).apply {
            text = " Lv.6 "
            textSize = 11f
            setTextColor(Color.WHITE)
            setTypeface(Typeface.DEFAULT, Typeface.BOLD)
            gravity = Gravity.CENTER
            background = roundedRect(accent(), dp(10), Color.TRANSPARENT)
        }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(22)).apply { setMargins(dp(8), 0, 0, 0) })
        profileText.addView(nameRow)
        profileText.addView(normalText("愿每一句名言，温暖你的一天", 13f, COLOR_SECONDARY).apply { setPadding(0, dp(5), 0, 0) })
        profile.addView(profileText, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        profile.addView(normalText("⚙", 26f, COLOR_SECONDARY), LinearLayout.LayoutParams(dp(34), LinearLayout.LayoutParams.WRAP_CONTENT))
        body.addView(profile)

        val daily = dailyQuote()
        val dailyCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = roundedRect(Color.WHITE, dp(16), COLOR_BORDER)
            elevation = dp(2).toFloat()
        }
        dailyCard.addView(rowHeader("今日推荐", todayLabel()))
        dailyCard.addView(normalText("“", 36f, 0xFFE4BE92.toInt()).apply { setPadding(0, dp(12), 0, 0) })
        dailyCard.addView(titleText(daily.content, 22f).apply {
            gravity = Gravity.CENTER
            setLineSpacing(dp(5).toFloat(), 1.0f)
            setPadding(dp(10), dp(8), dp(10), dp(8))
        })
        dailyCard.addView(normalText("—— ${daily.author}", 15f, COLOR_SECONDARY).apply { gravity = Gravity.CENTER })
        dailyCard.addView(dotIndicator(), matchWrap(top = 12))
        body.addView(dailyCard, matchWrap(top = 18))

        val stats = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(18), dp(12), dp(18))
            background = roundedRect(Color.WHITE, dp(16), COLOR_BORDER)
        }
        stats.addView(statBlock("连续打卡", "${streakDays()}", "天", "再接再厉！"), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        val divider = View(this).apply { setBackgroundColor(COLOR_BORDER) }
        stats.addView(divider, LinearLayout.LayoutParams(dp(1), dp(70)))
        stats.addView(statBlock("累计生成", "${generatedCount()}", "句", "坚持阅读"), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        body.addView(stats, matchWrap(top = 14))

        val menu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedRect(Color.WHITE, dp(16), COLOR_BORDER)
        }
        menu.addView(switchRow("每日推送", "每天推送一句名言到通知栏"))
        menu.addView(menuRow("历史记录"))
        menu.addView(menuRow("设置") { showSettingsPage = true; renderCurrentTab() })
        menu.addView(menuRow("关于我们"))
        body.addView(menu, matchWrap(top = 16))
    }


    private fun renderSettings() {
        val body = scrollBody(dp(16), dp(18), dp(16), dp(24))
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(normalText("‹", 30f, COLOR_TEXT).apply {
            setOnClickListener {
                showSettingsPage = false
                renderCurrentTab()
            }
        }, LinearLayout.LayoutParams(dp(40), LinearLayout.LayoutParams.WRAP_CONTENT))
        header.addView(titleText("设置", 21f).apply { gravity = Gravity.CENTER }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(normalText("", 1f, COLOR_TEXT), LinearLayout.LayoutParams(dp(40), LinearLayout.LayoutParams.WRAP_CONTENT))
        body.addView(header)

        val versionCard = settingsCard()
        versionCard.addView(rowHeader("版本号", "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"))
        body.addView(versionCard, matchWrap(top = 16))

        val fontCard = settingsCard()
        val fontValue = normalText(fontLabels[fontScaleIndex], 14f, accentDark())
        val fontHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(titleText("字体大小", 16f), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(fontValue)
        }
        val preview = titleText("字体预览：成功在于坚持。", 16f).apply {
            setPadding(0, dp(12), 0, dp(6))
        }
        fontCard.addView(fontHeader)
        fontCard.addView(preview)
        fontCard.addView(SeekBar(this).apply {
            max = fontLabels.lastIndex
            progress = fontScaleIndex
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser) {
                        fontScaleIndex = progress.coerceIn(fontLabels.indices)
                        preferences.edit().putInt(KEY_FONT_SCALE, fontScaleIndex).apply()
                        fontValue.text = fontLabels[fontScaleIndex]
                        preview.textSize = scaledSize(16f)
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

                override fun onStopTrackingTouch(seekBar: SeekBar?) {
                    renderCurrentTab()
                }
            })
        })
        body.addView(fontCard, matchWrap(top = 12))

        val themeCard = settingsCard()
        themeCard.addView(rowHeader("主题颜色", themeOptions[selectedThemeIndex].name))
        val themeRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(14), 0, 0)
        }
        themeOptions.forEachIndexed { index, option ->
            val selected = index == selectedThemeIndex
            themeRow.addView(TextView(this).apply {
                text = option.name
                textSize = scaledSize(14f)
                gravity = Gravity.CENTER
                setTypeface(Typeface.DEFAULT, if (selected) Typeface.BOLD else Typeface.NORMAL)
                setTextColor(if (selected) Color.WHITE else COLOR_TEXT)
                background = roundedRect(if (selected) option.accent else Color.WHITE, dp(14), option.accent)
                setOnClickListener {
                    selectedThemeIndex = index
                    preferences.edit().putInt(KEY_THEME_INDEX, selectedThemeIndex).apply()
                    window.statusBarColor = appBackground()
                    renderCurrentTab()
                }
            }, LinearLayout.LayoutParams(0, dp(44), 1f).apply {
                setMargins(if (index == 0) 0 else dp(8), 0, 0, 0)
            })
        }
        themeCard.addView(themeRow)
        body.addView(themeCard, matchWrap(top = 12))
    }
    private fun quoteListCard(quote: Quote, showDelete: Boolean): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(12))
            background = roundedRect(Color.WHITE, dp(12), COLOR_BORDER)
            elevation = dp(2).toFloat()
        }
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val textCol = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        textCol.addView(titleText(quote.content, 16f).apply {
            setLineSpacing(dp(4).toFloat(), 1.0f)
        })
        textCol.addView(normalText("—— ${quote.author}", 13f, COLOR_SECONDARY).apply { setPadding(0, dp(8), 0, 0) })
        row.addView(textCol, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(iconText(if (isFavorite(quote)) "♥" else "♡", if (isFavorite(quote)) COLOR_HEART else COLOR_MUTED) {
            toggleFavorite(quote)
            renderCurrentTab()
        }, LinearLayout.LayoutParams(dp(44), dp(44)))
        card.addView(row)

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
            setPadding(0, dp(6), 0, 0)
        }
        actions.addView(iconText("⌯", COLOR_MUTED) { shareQuote(quote) }, LinearLayout.LayoutParams(dp(42), dp(36)))
        if (showDelete) {
            actions.addView(iconText("⌫", COLOR_MUTED) {
                removeFavorite(quote)
                renderCurrentTab()
            }, LinearLayout.LayoutParams(dp(42), dp(36)))
        }
        card.addView(actions)
        return card
    }

    private fun categoryChips(items: List<String>, selected: String, onSelected: (String) -> Unit): HorizontalScrollView {
        val scroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        items.forEach { category ->
            row.addView(chip(category, category == selected) { onSelected(category) }, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                dp(38)
            ).apply { setMargins(0, 0, dp(10), 0) })
        }
        scroll.addView(row)
        return scroll
    }

    private fun authorChips(): HorizontalScrollView {
        val scroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        authors.take(8).forEach { author ->
            row.addView(chip(author, author == searchAuthor) {
                searchAuthor = author
                renderCurrentTab()
            }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(36)).apply { setMargins(0, 0, dp(8), 0) })
        }
        scroll.addView(row)
        return scroll
    }

    private fun chip(text: String, selected: Boolean, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            this.text = text
            gravity = Gravity.CENTER
            textSize = 14f
            setTypeface(Typeface.DEFAULT, if (selected) Typeface.BOLD else Typeface.NORMAL)
            setTextColor(if (selected) Color.WHITE else COLOR_TEXT)
            setPadding(dp(18), 0, dp(18), 0)
            background = roundedRect(if (selected) accent() else Color.WHITE, dp(12), if (selected) accent() else COLOR_BORDER)
            setOnClickListener { onClick() }
        }
    }

    private fun rowHeader(left: String, right: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(titleText(left, 16f), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(normalText(right, 13f, COLOR_SECONDARY))
        }
    }

    private fun settingsCard(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = roundedRect(Color.WHITE, dp(16), COLOR_BORDER)
            elevation = dp(2).toFloat()
        }
    }

    private fun topTitle(title: String, showBack: Boolean): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(normalText(if (showBack) "‹" else "", 30f, COLOR_TEXT), LinearLayout.LayoutParams(dp(40), LinearLayout.LayoutParams.WRAP_CONTENT))
            addView(titleText(title, 21f).apply { gravity = Gravity.CENTER }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(normalText("", 1f, COLOR_TEXT), LinearLayout.LayoutParams(dp(40), LinearLayout.LayoutParams.WRAP_CONTENT))
        }
    }

    private fun emptyState(title: String, subtitle: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(26), dp(20), dp(26))
            addView(normalText("♡", 44f, 0xFFEAC8B0.toInt()).apply { gravity = Gravity.CENTER })
            addView(titleText(title, 16f).apply { gravity = Gravity.CENTER; setPadding(0, dp(8), 0, 0) })
            addView(normalText(subtitle, 14f, COLOR_SECONDARY).apply { gravity = Gravity.CENTER; setPadding(0, dp(4), 0, 0) })
        }
    }

    private fun statBlock(label: String, number: String, unit: String, hint: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            addView(normalText(label, 13f, COLOR_SECONDARY).apply { gravity = Gravity.CENTER })
            addView(TextView(this@MainActivity).apply {
                text = "$number $unit"
                textSize = 30f
                gravity = Gravity.CENTER
                setTextColor(COLOR_TEXT)
                setTypeface(Typeface.DEFAULT, Typeface.BOLD)
            })
            addView(normalText(hint, 12f, COLOR_SECONDARY).apply { gravity = Gravity.CENTER })
        }
    }

    private fun switchRow(title: String, subtitle: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(14), dp(12), dp(14))
            val texts = LinearLayout(this@MainActivity).apply { orientation = LinearLayout.VERTICAL }
            texts.addView(titleText(title, 15f))
            texts.addView(normalText(subtitle, 12f, COLOR_SECONDARY).apply { setPadding(0, dp(3), 0, 0) })
            addView(texts, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(Switch(this@MainActivity).apply {
                isChecked = preferences.getBoolean(KEY_PUSH, true)
                setOnCheckedChangeListener { _, checked -> preferences.edit().putBoolean(KEY_PUSH, checked).apply() }
            })
        }
    }

    private fun menuRow(title: String, onClick: (() -> Unit)? = null): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(15))
            addView(titleText(title, 15f), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(normalText("›", 24f, COLOR_MUTED))
            if (onClick != null) {
                isClickable = true
                setOnClickListener { onClick() }
            }
        }
    }

    private fun scrollBody(left: Int, top: Int, right: Int, bottom: Int): LinearLayout {
        val scrollView = ScrollView(this).apply {
            setFillViewport(true)
            setBackgroundColor(appBackground())
        }
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(left, top, right, bottom)
        }
        scrollView.addView(body, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        ))
        contentFrame.addView(scrollView, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))
        return body
    }

    private fun titleText(text: String, size: Float): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(COLOR_TEXT)
            setTypeface(Typeface.DEFAULT, Typeface.BOLD)
            includeFontPadding = true
        }
    }

    private fun normalText(text: String, size: Float, color: Int): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            includeFontPadding = true
        }
    }

    private fun iconText(text: String, color: Int, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            this.text = text
            gravity = Gravity.CENTER
            textSize = 24f
            setTextColor(color)
            setOnClickListener { onClick() }
        }
    }

    private fun primaryButton(text: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            this.text = text
            isAllCaps = false
            textSize = 18f
            setTypeface(Typeface.DEFAULT, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = gradientRounded(accentLight(), accentDark(), dp(16))
            elevation = dp(4).toFloat()
            setOnClickListener { onClick() }
        }
    }

    private fun outlineButton(text: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            this.text = text
            isAllCaps = false
            textSize = 16f
            setTextColor(accentDark())
            background = roundedRect(Color.WHITE, dp(14), 0xFFEED6BE.toInt())
            setOnClickListener { onClick() }
        }
    }

    private fun smallTextButton(text: String, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(accentDark())
            setTypeface(Typeface.DEFAULT, Typeface.BOLD)
            setPadding(dp(8), 0, dp(8), 0)
            setOnClickListener { onClick() }
        }
    }

    private fun dotIndicator(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            val active = currentIndex % 4
            for (i in 0 until 4) {
                addView(View(this@MainActivity).apply {
                    background = roundedRect(if (i == active) accent() else 0xFFEBDCCB.toInt(), dp(4), Color.TRANSPARENT)
                }, LinearLayout.LayoutParams(if (i == active) dp(8) else dp(7), dp(7)).apply { setMargins(dp(4), 0, dp(4), 0) })
            }
        }
    }

    private fun layeredCardBackground(): GradientDrawable {
        return GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(Color.WHITE, 0xFFFFFAF3.toInt())).apply {
            cornerRadius = dp(16).toFloat()
            setStroke(dp(1), 0xFFEED8C1.toInt())
        }
    }

    private fun roundedRect(fill: Int, radius: Int, stroke: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(fill)
            cornerRadius = radius.toFloat()
            if (stroke != Color.TRANSPARENT) {
                setStroke(dp(1), stroke)
            }
        }
    }

    private fun gradientRounded(start: Int, end: Int, radius: Int): GradientDrawable {
        return GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(start, end)).apply {
            cornerRadius = radius.toFloat()
        }
    }

    private fun matchWrap(top: Int = 0, bottom: Int = 0, height: Int = LinearLayout.LayoutParams.WRAP_CONTENT): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, height).apply {
            setMargins(0, top, 0, bottom)
        }
    }

    private fun currentQuote(): Quote = quotes[currentIndex]

    private fun ensureCurrentQuoteMatchesHomeCategory() {
        if (currentQuote().category != selectedHomeCategory) {
            showQuote(firstQuoteForCategory(selectedHomeCategory), render = false)
        }
    }

    private fun firstQuoteForCategory(category: String): Quote {
        return quotePool(category).first()
    }

    private fun quotePool(category: String): List<Quote> {
        return quotes.filter { category == "全部" || it.category == category }.ifEmpty { quotes }
    }

    private fun randomQuote(category: String): Quote {
        val pool = quotePool(category)
        if (pool.size == 1) return pool.first()
        var next = pool[random.nextInt(pool.size)]
        while (next.id == currentQuote().id) {
            next = pool[random.nextInt(pool.size)]
        }
        return next
    }

    private fun nextQuoteInCategory(category: String): Quote {
        val pool = quotePool(category)
        val indexInPool = pool.indexOfFirst { it.id == currentQuote().id }
        val nextIndex = if (indexInPool < 0) 0 else (indexInPool + 1) % pool.size
        return pool[nextIndex]
    }

    private fun showQuote(quote: Quote, render: Boolean = true) {
        currentIndex = quotes.indexOfFirst { it.id == quote.id }.coerceAtLeast(0)
        preferences.edit().putInt(KEY_INDEX, currentIndex).apply()
        if (render) renderCurrentTab()
    }

    private fun dailyQuote(): Quote {
        val calendar = Calendar.getInstance()
        val stableDay = calendar.get(Calendar.YEAR) * 400 + calendar.get(Calendar.DAY_OF_YEAR)
        return quotes[Math.abs(stableDay) % quotes.size]
    }

    private fun todayLabel(): String {
        val calendar = Calendar.getInstance()
        return "${calendar.get(Calendar.MONTH) + 1}月${calendar.get(Calendar.DAY_OF_MONTH)}日"
    }

    private fun searchResults(): List<Quote> {
        val keyword = searchKeyword.trim()
        return quotes.filter { quote ->
            val keywordMatched = keyword.isBlank()
                || quote.content.contains(keyword, ignoreCase = true)
                || quote.author.contains(keyword, ignoreCase = true)
                || quote.category.contains(keyword, ignoreCase = true)
            val categoryMatched = searchCategory == "全部" || quote.category == searchCategory
            val authorMatched = searchAuthor == "全部作者" || quote.author == searchAuthor
            keywordMatched && categoryMatched && authorMatched
        }
    }

    private fun favoriteIds(): MutableSet<String> {
        return preferences.getStringSet(KEY_FAVORITES, emptySet()).orEmpty().toMutableSet()
    }

    private fun favoriteQuotes(): List<Quote> {
        val ids = favoriteIds()
        return quotes.filter { ids.contains(it.id.toString()) }
    }

    private fun isFavorite(quote: Quote): Boolean {
        return favoriteIds().contains(quote.id.toString())
    }

    private fun toggleFavorite(quote: Quote) {
        val ids = favoriteIds()
        val key = quote.id.toString()
        val added = if (ids.contains(key)) {
            ids.remove(key)
            false
        } else {
            ids.add(key)
            true
        }
        preferences.edit().putStringSet(KEY_FAVORITES, ids).apply()
        Toast.makeText(this, if (added) "已收藏" else "已取消收藏", Toast.LENGTH_SHORT).show()
    }

    private fun removeFavorite(quote: Quote) {
        val ids = favoriteIds()
        ids.remove(quote.id.toString())
        preferences.edit().putStringSet(KEY_FAVORITES, ids).apply()
        Toast.makeText(this, "已删除收藏", Toast.LENGTH_SHORT).show()
    }

    private fun shareQuote(quote: Quote) {
        val text = "“${quote.content}”\n—— ${quote.author}\n来自随机名言生成器"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, "分享名言"))
    }

    private fun addGeneratedCount() {
        preferences.edit().putInt(KEY_GENERATED_COUNT, generatedCount() + 1).apply()
    }

    private fun generatedCount(): Int = preferences.getInt(KEY_GENERATED_COUNT, 128)

    private fun streakDays(): Int = preferences.getInt(KEY_STREAK_DAYS, 12)


    private fun currentTheme(): ThemeOption {
        return themeOptions[selectedThemeIndex.coerceIn(themeOptions.indices)]
    }

    private fun appBackground(): Int = currentTheme().background

    private fun panelSoft(): Int = currentTheme().panelSoft

    private fun accent(): Int = currentTheme().accent

    private fun accentLight(): Int = currentTheme().accentLight

    private fun accentDark(): Int = currentTheme().accentDark

    private fun selectionSurface(): Int = currentTheme().selectionSurface

    private fun scaledSize(base: Float): Float {
        return (base + fontDelta()).coerceAtLeast(10f)
    }

    private fun fontDelta(): Float {
        return when (fontScaleIndex) {
            0 -> -2f
            2 -> 2f
            else -> 0f
        }
    }
    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density + 0.5f).toInt()
    }

    companion object {
        private const val KEY_INDEX = "current_quote_index"
        private const val KEY_TAB = "current_tab"
        private const val KEY_HOME_CATEGORY = "home_category"
        private const val KEY_SEARCH_KEYWORD = "search_keyword"
        private const val KEY_SEARCH_CATEGORY = "search_category"
        private const val KEY_SEARCH_AUTHOR = "search_author"
        private const val KEY_EDIT_FAVORITES = "edit_favorites"
        private const val KEY_SHOW_SETTINGS = "show_settings"
        private const val KEY_FONT_SCALE = "font_scale"
        private const val KEY_THEME_INDEX = "theme_index"
        private const val KEY_FAVORITES = "favorite_ids"
        private const val KEY_GENERATED_COUNT = "generated_count"
        private const val KEY_STREAK_DAYS = "streak_days"
        private const val KEY_PUSH = "daily_push"

        private const val COLOR_BACKGROUND = 0xFFFCF6EF.toInt()
        private const val COLOR_PANEL_SOFT = 0xFFF6EFEB.toInt()
        private const val COLOR_BORDER = 0xFFEADFD4.toInt()
        private const val COLOR_TEXT = 0xFF2B211B.toInt()
        private const val COLOR_SECONDARY = 0xFF9A8D82.toInt()
        private const val COLOR_MUTED = 0xFF8D8782.toInt()
        private const val COLOR_ACCENT = 0xFFD9954B.toInt()
        private const val COLOR_ACCENT_LIGHT = 0xFFE2A45C.toInt()
        private const val COLOR_ACCENT_DARK = 0xFFC17625.toInt()
        private const val COLOR_HEART = 0xFFF45145.toInt()
    }
}
