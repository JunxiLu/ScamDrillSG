package sg.scamdrill.data

/**
 * Interface text. Chinese, Malay and Tamil were machine-drafted: have native speakers review before a demo.
 * Positional format arguments use "%1\$s" so translations can reorder them.
 */
object Strings {
    val appTitle = L("Scam Drill SG", "防骗演练 SG", "Latihan Anti-Penipuan SG", "மோசடி பயிற்சி SG")
    val tagline = L(
        "Practise against scam calls and messages in your own language. The scammer is an AI. Nothing is real.",
        "用您熟悉的语言练习应对诈骗电话和信息。骗子由AI扮演，一切都不是真的。",
        "Berlatih menghadapi panggilan dan mesej penipuan dalam bahasa anda sendiri. Penipu itu ialah AI. Semuanya bukan sebenar.",
        "உங்கள் சொந்த மொழியில் மோசடி அழைப்புகள் மற்றும் செய்திகளை எதிர்கொள்ளப் பயிற்சி செய்யுங்கள். மோசடிக்காரர் ஒரு AI. எதுவும் உண்மையானது அல்ல.",
    )
    val language = L("Language", "语言", "Bahasa", "மொழி")
    val scenario = L("Scenario", "情景", "Senario", "சூழ்நிலை")
    val mode = L("How should they contact you?", "对方怎样联系您？", "Bagaimana mereka menghubungi anda?", "அவர்கள் உங்களை எப்படித் தொடர்புகொள்வது?")
    val modeCall = L("📞 Phone call", "📞 电话", "📞 Panggilan telefon", "📞 தொலைபேசி அழைப்பு")
    val modeChat = L("💬 WhatsApp chat", "💬 WhatsApp 聊天", "💬 Sembang WhatsApp", "💬 WhatsApp அரட்டை")
    val start = L("Start simulation", "开始演练", "Mula simulasi", "பயிற்சியைத் தொடங்கு")
    val dialectNote = L(
        "Phone speech engines don't support %1\$s yet, so this is chat only. Romanisation (%2\$s) is shown under each message.",
        "手机语音引擎暂不支持%1\$s，所以只能用聊天模式。每条信息下方会显示拼音（%2\$s）。",
        "Enjin suara telefon belum menyokong %1\$s, jadi hanya mod sembang. Rumi (%2\$s) dipaparkan di bawah setiap mesej.",
        "தொலைபேசி குரல் இயந்திரங்கள் இன்னும் %1\$s மொழியை ஆதரிக்கவில்லை, எனவே அரட்டை மட்டுமே. ஒவ்வொரு செய்திக்கும் கீழே ஒலிபெயர்ப்பு (%2\$s) காட்டப்படும்.",
    )
    val dialectAi = L(
        "Dialect text is AI-generated and may not be perfect.",
        "方言内容由AI生成，可能不完全准确。",
        "Teks dialek dijana oleh AI dan mungkin tidak tepat sepenuhnya.",
        "கிளைமொழி உரை AI ஆல் உருவாக்கப்பட்டது, முழுமையாகச் சரியாக இல்லாமல் இருக்கலாம்.",
    )
    val privacy = L(
        "Use made-up details only. Never enter your real NRIC, card number, OTP or passwords. Your replies are sent to an AI service to generate the scammer's lines.",
        "请只使用虚构的资料。切勿输入真实的身份证号码、卡号、一次性密码（OTP）或密码。您的回复会发送给AI服务以生成骗子的对白。",
        "Gunakan butiran rekaan sahaja. Jangan masukkan NRIC, nombor kad, OTP atau kata laluan sebenar anda. Jawapan anda dihantar kepada perkhidmatan AI untuk menjana dialog penipu.",
        "கற்பனையான விவரங்களை மட்டுமே பயன்படுத்துங்கள். உங்கள் உண்மையான NRIC, அட்டை எண், OTP அல்லது கடவுச்சொற்களை ஒருபோதும் உள்ளிட வேண்டாம். மோசடிக்காரரின் வசனங்களை உருவாக்க உங்கள் பதில்கள் ஒரு AI சேவைக்கு அனுப்பப்படும்.",
    )
    private const val NO_KEY_EN = "No AI key is set. Add LLM_API_KEY to local.properties and rebuild the app."
    val noKey = L(NO_KEY_EN, NO_KEY_EN, NO_KEY_EN, NO_KEY_EN)

    val simulation = L("SCAM SIMULATION", "诈骗模拟", "SIMULASI PENIPUAN", "மோசடி உருவகப்படுத்தல்")
    val canEnd = L("You can end it at any time", "您可以随时结束", "Anda boleh tamatkan bila-bila masa", "எப்போது வேண்டுமானாலும் முடிக்கலாம்")
    val playing = L("Playing %s", "扮演：%s", "Berlakon sebagai %s", "%s ஆக நடிக்கிறார்")
    val calling = L("Calling…", "正在接通…", "Memanggil…", "அழைக்கிறது…")
    val speaking = L("%s is speaking…", "%s 正在说话…", "%s sedang bercakap…", "%s பேசுகிறார்…")
    val thinking = L("Waiting for %s…", "等待%s回应…", "Menunggu %s…", "%s க்காகக் காத்திருக்கிறது…")
    val typing = L("typing…", "正在输入…", "sedang menaip…", "தட்டச்சு செய்கிறார்…")
    val listening = L("Listening… speak now", "正在聆听…请说话", "Mendengar… sila bercakap", "கேட்கிறது… இப்போது பேசுங்கள்")
    val yourTurnMic = L("Your turn. Tap 🎤 to talk", "轮到您了。点击 🎤 说话", "Giliran anda. Tekan 🎤 untuk bercakap", "உங்கள் முறை. பேச 🎤 ஐத் தட்டவும்")
    val yourTurnText = L("Your turn. Type your reply below", "轮到您了。请在下方输入回复", "Giliran anda. Taip jawapan di bawah", "உங்கள் முறை. கீழே பதிலைத் தட்டச்சு செய்யவும்")
    val replies = L("%1\$d of %2\$d replies", "已回复 %1\$d / %2\$d 次", "%1\$d daripada %2\$d jawapan", "%2\$d இல் %1\$d பதில்கள்")
    val showTranscript = L("Show transcript", "显示对话记录", "Tunjuk transkrip", "உரையாடலைக் காட்டு")
    val hideTranscript = L("Hide transcript", "隐藏对话记录", "Sembunyi transkrip", "உரையாடலை மறை")
    val mute = L("Mute", "静音", "Senyap", "ஒலியடக்கு")
    val unmute = L("Unmute", "取消静音", "Nyahsenyap", "ஒலியை இயக்கு")
    val end = L("End simulation", "结束演练", "Tamatkan simulasi", "பயிற்சியை முடி")
    val speakHint = L(
        "Speak in %s. Tap 🎤 to interrupt, or say \"stop\" to end.",
        "请用%s说话。点击 🎤 可打断对方，说“停”即可结束。",
        "Bercakap dalam %s. Tekan 🎤 untuk mencelah, atau sebut \"berhenti\" untuk tamat.",
        "%s இல் பேசுங்கள். இடைமறிக்க 🎤 ஐத் தட்டவும், முடிக்க \"நிறுத்து\" என்று சொல்லுங்கள்.",
    )
    val typeMessage = L("Type a message", "输入信息", "Taip mesej", "செய்தியைத் தட்டச்சு செய்யவும்")
    val aiNotReal = L("AI · Not a real person", "AI · 并非真人", "AI · Bukan orang sebenar", "AI · உண்மையான நபர் அல்ல")
    val you = L("You", "您", "Anda", "நீங்கள்")
    val aiRoleplay = L("AI role-play", "AI角色扮演", "Lakonan AI", "AI பாத்திர நடிப்பு")
    val voiceMissing = L(
        "This phone has no %s voice installed, so replies are shown as text. You can add one in Settings › Text-to-speech.",
        "此手机未安装%s语音，回复将以文字显示。可在 设置 › 文字转语音 中添加。",
        "Telefon ini tiada suara %s, jadi jawapan dipaparkan sebagai teks. Anda boleh menambahnya di Tetapan › Teks-ke-pertuturan.",
        "இந்தத் தொலைபேசியில் %s குரல் நிறுவப்படவில்லை, எனவே பதில்கள் உரையாகக் காட்டப்படும். அமைப்புகள் › உரையிலிருந்து பேச்சு இல் சேர்க்கலாம்.",
    )
    val micMissing = L(
        "Voice input isn't available (no microphone permission or speech service). Type your replies instead.",
        "无法使用语音输入（没有麦克风权限或语音服务）。请改用打字回复。",
        "Input suara tidak tersedia (tiada kebenaran mikrofon atau perkhidmatan pertuturan). Sila taip jawapan anda.",
        "குரல் உள்ளீடு கிடைக்கவில்லை (மைக்ரோஃபோன் அனுமதி அல்லது பேச்சுச் சேவை இல்லை). பதில்களைத் தட்டச்சு செய்யவும்.",
    )

    val debriefTitle = L("How did you do?", "您的表现如何？", "Bagaimana prestasi anda?", "நீங்கள் எப்படிச் செய்தீர்கள்?")
    val analysing = L("Reviewing your conversation…", "正在分析您的对话…", "Menyemak perbualan anda…", "உங்கள் உரையாடலை மதிப்பாய்வு செய்கிறது…")
    val resisted = L("✅ You didn't fall for it", "✅ 您没有上当", "✅ Anda tidak tertipu", "✅ நீங்கள் ஏமாறவில்லை")
    val partial = L("⚠️ You gave away some information", "⚠️ 您透露了一些资料", "⚠️ Anda mendedahkan sebahagian maklumat", "⚠️ நீங்கள் சில தகவல்களைக் கொடுத்துவிட்டீர்கள்")
    val scammed = L("❌ You would have been scammed", "❌ 您可能已经被骗了", "❌ Anda mungkin telah ditipu", "❌ நீங்கள் ஏமாற்றப்பட்டிருப்பீர்கள்")
    val score = L("Score: %d/100", "得分：%d/100", "Markah: %d/100", "மதிப்பெண்: %d/100")
    val leaked = L("What you gave away", "您透露了什么", "Apa yang anda dedahkan", "நீங்கள் கொடுத்தவை")
    val redFlags = L("Red flags to spot", "应留意的危险信号", "Tanda bahaya yang patut dikesan", "கவனிக்க வேண்டிய எச்சரிக்கைக் குறிகள்")
    val didWell = L("What you did well", "您做得好的地方", "Apa yang anda lakukan dengan baik", "நீங்கள் நன்றாகச் செய்தவை")
    val tips = L("Tips for next time", "下次的建议", "Tip untuk lain kali", "அடுத்த முறைக்கான குறிப்புகள்")
    val transcript = L("Transcript", "对话记录", "Transkrip", "உரையாடல் பதிவு")
    val nothingToReview = L(
        "You ended before replying, so there's nothing to review.",
        "您在回复之前就结束了，所以没有可分析的内容。",
        "Anda tamat sebelum membalas, jadi tiada apa untuk disemak.",
        "நீங்கள் பதிலளிக்கும் முன்பே முடித்துவிட்டீர்கள், எனவே மதிப்பாய்வு செய்ய எதுவும் இல்லை.",
    )
    val realHelp = L("If this happens for real", "如果真的遇到", "Jika ini berlaku sebenarnya", "இது உண்மையில் நடந்தால்")
    val realHelpLines = listOf(
        L(
            "Hang up or stop replying. Banks and the government will never ask you to transfer money, or give your OTP or passwords, over a call or chat.",
            "挂断电话或停止回复。银行和政府绝不会通过电话或聊天要求您转账，或索取一次性密码（OTP）或密码。",
            "Letak telefon atau berhenti membalas. Bank dan kerajaan tidak akan sekali-kali meminta anda memindahkan wang atau memberikan OTP atau kata laluan melalui panggilan atau sembang.",
            "அழைப்பைத் துண்டிக்கவும் அல்லது பதிலளிப்பதை நிறுத்தவும். வங்கிகளும் அரசாங்கமும் அழைப்பு அல்லது அரட்டை மூலம் பணத்தை மாற்றவோ, OTP அல்லது கடவுச்சொற்களைத் தரவோ ஒருபோதும் கேட்காது.",
        ),
        L(
            "Check with official sources. Call the ScamShield Helpline at 1799, or call your bank using the number on the back of your card.",
            "向官方渠道核实。拨打 ScamShield 热线 1799，或用银行卡背面的号码致电银行。",
            "Semak dengan sumber rasmi. Hubungi Talian Bantuan ScamShield di 1799, atau hubungi bank anda menggunakan nombor di belakang kad anda.",
            "அதிகாரப்பூர்வ வழிகளில் சரிபார்க்கவும். ScamShield உதவி எண் 1799 ஐ அழைக்கவும், அல்லது உங்கள் அட்டையின் பின்புறத்தில் உள்ள எண்ணில் வங்கியை அழைக்கவும்.",
        ),
        L(
            "If you have already paid or shared details, call your bank immediately, use its kill switch to freeze your accounts, and make a police report.",
            "如果您已经付款或泄露资料，请立即联系银行，使用紧急冻结功能（kill switch）冻结户口，并向警方报案。",
            "Jika anda sudah membayar atau berkongsi butiran, hubungi bank anda segera, gunakan suis pemati (kill switch) untuk membekukan akaun anda, dan buat laporan polis.",
            "நீங்கள் ஏற்கனவே பணம் செலுத்தியிருந்தால் அல்லது விவரங்களைப் பகிர்ந்திருந்தால், உடனடியாக வங்கியை அழைத்து, kill switch மூலம் கணக்குகளை முடக்கி, காவல்துறையிடம் புகார் செய்யவும்.",
        ),
        L(
            "Tell your family and friends so they don't fall for the same scam.",
            "告诉家人和朋友，以免他们被同样的手法欺骗。",
            "Beritahu keluarga dan rakan supaya mereka tidak tertipu dengan cara yang sama.",
            "அதே மோசடியில் சிக்காமல் இருக்க உங்கள் குடும்பத்தினருக்கும் நண்பர்களுக்கும் சொல்லுங்கள்.",
        ),
    )
    val tryAgain = L("Try again", "再试一次", "Cuba lagi", "மீண்டும் முயற்சி செய்")
    val changeScenario = L("Change scenario", "更换情景", "Tukar senario", "சூழ்நிலையை மாற்று")
    val retry = L("Retry", "重试", "Cuba semula", "மீண்டும் முயல்")
    val error = L("Couldn't reach the AI service: %s", "无法连接AI服务：%s", "Tidak dapat menghubungi perkhidmatan AI: %s", "AI சேவையை அணுக முடியவில்லை: %s")
}
