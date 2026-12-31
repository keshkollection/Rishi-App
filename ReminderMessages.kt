package com.rishi.neetos

// Original notification copy. No profanity here: notifications can be read by others on a lock screen.
internal val reminderMessages: Map<String, List<String>> = mapOf(
    "neet" to listOf(
        "NEET ka ek topic uthao: 25 minute padho, 5 minute bina dekhe recall karo.",
        "Aaj ka Biology page line-by-line: jo line skip karoge, wahi yaad aayegi exam mein.",
        "Physics ke 10 numericals. Formula dekhna allowed, solution dekhna baad mein.",
        "Organic mein ratta kam, mechanism zyada. Ek reaction ka arrow-pushing likho.",
        "Mistake Notebook kholo. Purani galti repeat karna sabse mehenga hai.",
        "Ek diagram bina dekhe banao aur label karo. Phir app se match karo.",
        "NCERT ka ek example khud samjhao, jaise kisi junior ko padha rahe ho.",
        "Kal ka topic aaj 10 minute revise karo. Spaced revision ka free bonus.",
        "20 MCQ, timer on. Speed bhi syllabus ka hissa hai.",
        "Inorganic ki ek table revise karo. Choti sitting, pakki yaad.",
        "Genetics ka ek cross khud solve karo. Punnett square bolta hai sab sahi hoga.",
        "Units check karo, negative marking check karo, phir answer lock karo."
    ),
    "motivation" to listOf(
        "Perfect din ka wait mat karo. Agle 15 minute hi kaafi hain shuru karne ko.",
        "Kal se behtar hona hai, sabse behtar nahi. Ek block aur.",
        "Doctor banne wala din aise hi boring ghanton se banta hai.",
        "Shuru karna sabse mushkil part hai. Kitab khol li to aadha kaam ho gaya.",
        "Aaj ka chhota effort result wale din bada dikhega.",
        "Consistency chillati nahi, chupchaap rank sudharti hai.",
        "Ek weak topic aaj thoda kam weak karo. Bas itna mission.",
        "Jo samajh nahi aaya use mark karo, chhodo mat. Poochna bhi padhai hai.",
        "Tumne pehle bhi mushkil chapter nikala hai. Ye bhi niklega.",
        "Paani piyo, seedhe baitho, ek sawaal se shuru karo."
    ),
    "target" to listOf(
        "Target check: aaj ke study blocks tick karo aur agla chuno.",
        "Ek clear target likho: kaunsa chapter, kitne sawaal, kab tak.",
        "Aaj ka DPP pending hai to abhi 10 sawaal se shuru karo.",
        "Din khatam hone se pehle ek block Done mark karna hai.",
        "Sabse chhota pending task pehle nipta do. Momentum ban jaayega.",
        "Plan tab mein aaj ka topic add kiya? Kal revision wahi yaad dilayega.",
        "Agla 45 minute block: ek topic, zero tabs, zero reels.",
        "Raat ko khud se hisaab dena hai. Abhi ek entry achhi wali kar lo."
    ),
    "funny" to listOf(
        "Phone ki battery toh charge kar li, ab dimaag bhi charge kar le bhai.",
        "Kitab tumhe miss kar rahi hai. Usne status bhi daala hai.",
        "Chai break ka bhi break hota hai. Wapas aa jao.",
        "Highlighter garam ho gaya, concept abhi thanda hai. Recall karo.",
        "Mitochondria kaam pe hai. Tum bhi thoda powerhouse bano.",
        "Reel khatam nahi hogi, syllabus ho sakta hai. Choose wisely.",
        "Study table pe sirf photo nahi kheechni, baithna bhi hai.",
        "Neuron bol rahe hain: koi signal bhejo, hum bore ho rahe hain.",
        "Alarm ne apna kaam kar diya. Ab tumhari baari.",
        "Newton ka pehla law: sofa pe pada student pada hi rehta hai. External force: ye notification."
    ),
    "light" to listOf(
        "Arre future doctor, thoda padh bhi lo, sirf plan banane ki degree nahi milti.",
        "Kitab band hai aur confidence full. Interesting combination.",
        "Aaj 'bas 5 minute' wale 5 minute kitne ghante ke the?",
        "Bookmark wahi ka wahi hai. Usko bhi aage badhna hai.",
        "Timetable bahut sundar bana hai. Ab use follow karke bhi dekhein?",
        "Kal se pakka padhoge? Kal ne mana kar diya, aaj hi karo.",
        "Phone ko thoda rest do, bechara overtime kar raha hai."
    ),
    "medium" to listOf(
        "Bhai NEET ki preparation kar raha hai ya kitab ko ghur ke hypnotise?",
        "Doctor sahab, NCERT khol lo. Sirf phone unlock karne se AIR 1 nahi aayegi.",
        "Backlog ab itna bada hai ki usko alag roll number milna chahiye.",
        "Tumhare excuses ki mock test hoti toh 720/720 pakka tha.",
        "Syllabus dekh ke so gaye? Syllabus ne dekh liya, wo abhi bhi jaag raha hai.",
        "Screen time topper ban gaye. Ab thoda study time wala bhi try karo.",
        "Chapter ka naam yaad hai, andar kya hai wo suspense hai.",
        "Motivation video khatam. Ab asli video: tum aur ek sawaal."
    ),
    "dark" to listOf(
        "Backlog ne ghar bana liya hai, ab rent bhi maang raha hai. Eviction shuru karo.",
        "Tumhari NCERT itni nayi hai ki resale pe full price milega. Sharam karo, kholo.",
        "Scroll itna kiya hai ki thumb ko AIIMS mil jaaye. Baaki body ka socho.",
        "Aaj ka productivity report: saans li, phone dekha, ghoshit kiya 'thak gaya'. Kamaal.",
        "Exam date aage nahi badhti, tumhare bahane hi naye aate hain. Season 4 band karo.",
        "Physics ke formulae tumhe dekh ke unknown variable ban jaate hain. Parichay kar lo.",
        "Alarm snooze, chapter snooze, sapne full volume pe. Script badlo, hero.",
        "OMR sheet pe 'kal padhunga' wala option nahi hota. Abhi ek sawaal thok do.",
        "Reel wala creator apni kamai kar raha hai. Tum uske unpaid employee ho. Resign karo.",
        "Kitab pe dhool ki layer itni hai ki archaeology mein admission ho jaaye."
    ),
    "savage" to listOf(
        "Bahana number kitna hua? Counter overflow ho gaya. Ek sawaal solve karke reset karo.",
        "'Mood nahi hai' accha hai, par OMR mood nahi poochta. 5 minute, abhi.",
        "Tumne 'not studying' dabaya, honesty ke +4. Ab padhne ke bhi kama lo.",
        "Negotiation band. Ek page. Sirf ek. Itna toh chhipkali bhi palat de.",
        "Kal wala tum bahut mehnati hai, har kaam usko de dete ho. Aaj wale ko bhi job do.",
        "Itni creativity bahano mein? Thodi mnemonics mein lagao."
    ),
    "angry" to listOf(
        "Ek ghanta aur nikal gaya. Kitna syllabus hua ya kitab ko hi ghur rahe ho?",
        "Bas. Phone ulta rakho, kitab seedhi. Abhi.",
        "Reminder pe reminder. Jawab do ya padhai shuru karo.",
        "Target tumne chuna tha, maine nahi. Ab nibhao.",
        "Bahut ho gaya warm-up. 25 minute ka timer lagao.",
        "Doctor banna hai na? Toh doctor wali seriousness do minute ke liye abhi dikhao."
    ),
    "romantic" to listOf(
        "Sunno ji ❤️ aaj ka target complete kar lo, future doctor par proud feel karna hai.",
        "Doctor sahab ❤️ thoda padh lo, future bright banana hai.",
        "Sunno ❤️ ek chapter meri taraf se, phir break pakka.",
        "Aapka white coat wala sapna bahut pyaara hai. Usko aaj thoda time dijiye ❤️",
        "Paani pee lijiye, aankhen rest kijiye, phir saath mein ek topic ❤️",
        "Mehnat karte hue aap sabse acche lagte ho. Chaliye, ek block ❤️"
    ),
    "praise" to listOf(
        "Aaj ka target poora! Shabash. Ab light recall aur aaram bhi.",
        "Done count target tak pahunch gaya. Aaj ka tum respect deserve karta hai.",
        "Kamaal! Extra karna ho to sirf Mistake Notebook dekh lo, warna rest karo.",
        "Target complete. Neend bhi syllabus hai, time pe sona.",
        "Proud wala din. Kal isi ko repeat karna hai."
    ),
    "studying" to listOf(
        "Padhai chal rahi hai, badhiya. Block khatam ho to Done dabana.",
        "Lage raho. 2 minute paani aur stretch, phir wapas.",
        "Flow mein ho to disturb nahi karunga. Bas end mein 3 points recall karna.",
        "Good going. Jo doubt aaye use likh lo, rukna mat."
    ),
    "support" to listOf(
        "Aaj heavy lag raha ho to koi baat nahi. Saans lo, ek chhota sa kaam kaafi hai.",
        "Marks tumhari keemat nahi hain. Thoda break lo aur kisi apne se baat karo.",
        "Aaj sirf 10 minute bhi chalega. Apne saath narmi rakho.",
        "Agar bojh zyada lag raha hai to akele mat uthao. Tele-MANAS 14416 (India) pe baat kar sakte ho.",
        "Paani, khana, neend: pehle ye. Padhai iske baad bhi yahin hai."
    ),
    "rain" to listOf(
        "Baarish ho rahi hai bhai, chai le aur Biology revise kar. Mausam romantic hai, NEET nahi!",
        "Bahar paani, andar recall. Ek chapter ke short points dohrao.",
        "Baarish mein bahar jaana cancel, mock practice confirm?",
        "Mausam so-jaane wala hai. Khade ho ke ek page padho, neend bhag jaayegi."
    ),
    "hot" to listOf(
        "Garmi bahut hai, paani pee aur Physics ke numericals nipta.",
        "Dhoop tez hai. Andar raho, hydrate karo, ek DPP solve karo.",
        "Garmi mein lambi sitting nahi: 25 minute padho, paani break lo.",
        "Fan full, phone silent, Chemistry on."
    ),
    "cold" to listOf(
        "Thand hai, rajai bula rahi hai. Rajai ke saath nahi, table pe padho.",
        "Garam chai, ek Biology chapter. Deal?",
        "Thand mein haath jam rahe hain to ungliyon se cycle ke steps gino.",
        "Sweater pehno, neend utaaro, ek sawaal se shuru karo."
    )
)
