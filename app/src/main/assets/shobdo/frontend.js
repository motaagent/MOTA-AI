// Generated from https://github.com/muhib-karim/shobdo (commit f37e622), web/src. Apache-2.0.
// The ES module lines were removed so that a WebView can run it as one script.
"use strict";
const LEX = (() => {

// Auto-synced from shobdo_norm/en_bn_lexicon.json; verified by tests/test_norm_and_phonology_v2.py
const EN_BN_LEXICON = {
  "acronyms_word": {"COVID":"কোভিড","NASA":"নাসা","UNESCO":"ইউনেস্কো","UNICEF":"ইউনিসেফ","SAARC":"সার্ক","NATO":"ন্যাটো","BRAC":"ব্র্যাক","BUET":"বুয়েট","ASEAN":"আসিয়ান","FIFA":"ফিফা","ISRO":"ইসরো","OPEC":"ওপেক","LASER":"লেজার","RADAR":"রাডার","WASM":"ওয়াজম","ONNX":"অনিক্স"},
  "letters": {"A":"এ","B":"বি","C":"সি","D":"ডি","E":"ই","F":"এফ","G":"জি","H":"এইচ","I":"আই","J":"জে","K":"কে","L":"এল","M":"এম","N":"এন","O":"ও","P":"পি","Q":"কিউ","R":"আর","S":"এস","T":"টি","U":"ইউ","V":"ভি","W":"ডব্লিউ","X":"এক্স","Y":"ওয়াই","Z":"জেড"},
  "words": {"about":"অ্যাবাউট","access":"অ্যাক্সেস","account":"অ্যাকাউন্ট","action":"অ্যাকশন","active":"অ্যাক্টিভ","address":"অ্যাড্রেস","admin":"অ্যাডমিন","agency":"এজেন্সি","agent":"এজেন্ট","agenda":"অ্যাজেন্ডা","airport":"এয়ারপোর্ট","alarm":"অ্যালার্ম","album":"অ্যালবাম","alert":"অ্যালার্ট","algorithm":"অ্যালগরিদম","ambulance":"অ্যাম্বুলেন্স","america":"আমেরিকা","amount":"অ্যামাউন্ট","analysis":"অ্যানালাইসিস","android":"অ্যান্ড্রয়েড","answer":"অ্যানসার","app":"অ্যাপ","apple":"অ্যাপল","application":"অ্যাপ্লিকেশন","appointment":"অ্যাপয়েন্টমেন্ট","archive":"আর্কাইভ","area":"এরিয়া","article":"আর্টিকেল","assistant":"অ্যাসিস্ট্যান্ট","audio":"অডিও","audit":"অডিট","auto":"অটো","backup":"ব্যাকআপ","badge":"ব্যাজ","balance":"ব্যালেন্স","bank":"ব্যাংক","banking":"ব্যাংকিং","banner":"ব্যানার","bar":"বার","base":"বেস","batch":"ব্যাচ","battery":"ব্যাটারি","benchmark":"বেঞ্চমার্ক","beta":"বেটা","bike":"বাইক","bill":"বিল","block":"ব্লক","blog":"ব্লগ","bluetooth":"ব্লুটুথ","board":"বোর্ড","bonus":"বোনাস","book":"বুক","booking":"বুকিং","boss":"বস","box":"বক্স","branch":"ব্রাঞ্চ","brand":"ব্র্যান্ড","break":"ব্রেক","browser":"ব্রাউজার","budget":"বাজেট","bug":"বাগ","build":"বিল্ড","bus":"বাস","business":"বিজনেস","button":"বাটন","byte":"বাইট","cable":"কেবল","cache":"ক্যাশ","cafe":"ক্যাফে","calendar":"ক্যালেন্ডার","call":"কল","camera":"ক্যামেরা","camp":"ক্যাম্প","campaign":"ক্যাম্পেইন","campus":"ক্যাম্পাস","cancel":"ক্যানসেল","cancer":"ক্যানসার","card":"কার্ড","career":"ক্যারিয়ার","case":"কেস","cash":"ক্যাশ","center":"সেন্টার","centre":"সেন্টার","certificate":"সার্টিফিকেট","chair":"চেয়ার","chairman":"চেয়ারম্যান","challenge":"চ্যালেঞ্জ","champion":"চ্যাম্পিয়ন","channel":"চ্যানেল","charge":"চার্জ","chart":"চার্ট","chat":"চ্যাট","check":"চেক","checkpoint":"চেকপয়েন্ট","chief":"চিফ","chip":"চিপ","chrome":"ক্রোম","cinema":"সিনেমা","city":"সিটি","class":"ক্লাস","clear":"ক্লিয়ার","click":"ক্লিক","client":"ক্লায়েন্ট","clinic":"ক্লিনিক","clip":"ক্লিপ","clock":"ক্লক","close":"ক্লোজ","cloud":"ক্লাউড","club":"ক্লাব","coach":"কোচ","code":"কোড","coffee":"কফি","colab":"কোল্যাব","college":"কলেজ","color":"কালার","column":"কলাম","command":"কমান্ড","comment":"কমেন্ট","commission":"কমিশন","commit":"কমিট","committee":"কমিটি","company":"কোম্পানি","compiler":"কম্পাইলার","computer":"কম্পিউটার","conference":"কনফারেন্স","config":"কনফিগ","confirm":"কনফার্ম","connect":"কানেক্ট","contact":"কনট্যাক্ট","container":"কন্টেইনার","content":"কনটেন্ট","control":"কন্ট্রোল","copy":"কপি","core":"কোর","corona":"করোনা","cost":"কস্ট","counter":"কাউন্টার","country":"কান্ট্রি","course":"কোর্স","court":"কোর্ট","cover":"কভার","covid":"কোভিড","credit":"ক্রেডিট","cricket":"ক্রিকেট","crisis":"ক্রাইসিস","culture":"কালচার","cup":"কাপ","currency":"কারেন্সি","customer":"কাস্টমার","cycle":"সাইকেল","daily":"ডেইলি","dashboard":"ড্যাশবোর্ড","data":"ডেটা","database":"ডেটাবেস","dataset":"ডেটাসেট","date":"ডেট","deadline":"ডেডলাইন","deal":"ডিল","debit":"ডেবিট","debug":"ডিবাগ","decoder":"ডিকোডার","default":"ডিফল্ট","degree":"ডিগ্রি","delay":"ডিলে","delete":"ডিলিট","delivery":"ডেলিভারি","demo":"ডেমো","department":"ডিপার্টমেন্ট","deploy":"ডিপ্লয়","deposit":"ডিপোজিট","design":"ডিজাইন","desk":"ডেস্ক","desktop":"ডেস্কটপ","detail":"ডিটেইল","device":"ডিভাইস","dhaka":"ঢাকা","dialect":"ডায়ালেক্ট","dictation":"ডিকটেশন","digital":"ডিজিটাল","dinner":"ডিনার","direct":"ডিরেক্ট","director":"ডিরেক্টর","discount":"ডিসকাউন্ট","disk":"ডিস্ক","display":"ডিসপ্লে","district":"ডিস্ট্রিক্ট","docker":"ডকার","doctor":"ডক্টর","document":"ডকুমেন্ট","dollar":"ডলার","domain":"ডোমেইন","done":"ডান","double":"ডাবল","download":"ডাউনলোড","draft":"ড্রাফট","drama":"ড্রামা","drive":"ড্রাইভ","driver":"ড্রাইভার","drop":"ড্রপ","duty":"ডিউটি","edge":"এজ","edit":"এডিট","editor":"এডিটর","education":"এডুকেশন","effect":"ইফেক্ট","election":"ইলেকশন","email":"ইমেইল","emergency":"ইমার্জেন্সি","encoder":"এনকোডার","energy":"এনার্জি","engine":"ইঞ্জিন","engineer":"ইঞ্জিনিয়ার","english":"ইংলিশ","entry":"এন্ট্রি","error":"এরর","event":"ইভেন্ট","exam":"এক্সাম","example":"এক্সাম্পল","excel":"এক্সেল","exchange":"এক্সচেঞ্জ","export":"এক্সপোর্ট","express":"এক্সপ্রেস","extension":"এক্সটেনশন","extra":"এক্সট্রা","facebook":"ফেসবুক","factory":"ফ্যাক্টরি","fail":"ফেইল","family":"ফ্যামিলি","fan":"ফ্যান","fast":"ফাস্ট","feature":"ফিচার","fee":"ফি","feedback":"ফিডব্যাক","festival":"ফেস্টিভ্যাল","file":"ফাইল","film":"ফিল্ম","filter":"ফিল্টার","final":"ফাইনাল","finance":"ফাইন্যান্স","fine":"ফাইন","fire":"ফায়ার","fix":"ফিক্স","flag":"ফ্ল্যাগ","flat":"ফ্ল্যাট","flight":"ফ্লাইট","floor":"ফ্লোর","flow":"ফ্লো","focus":"ফোকাস","folder":"ফোল্ডার","follow":"ফলো","food":"ফুড","football":"ফুটবল","form":"ফর্ম","format":"ফরম্যাট","forum":"ফোরাম","frame":"ফ্রেম","free":"ফ্রি","fresh":"ফ্রেশ","friend":"ফ্রেন্ড","front":"ফ্রন্ট","full":"ফুল","function":"ফাংশন","fund":"ফান্ড","future":"ফিউচার","gallery":"গ্যালারি","game":"গেম","gas":"গ্যাস","gate":"গেট","general":"জেনারেল","gift":"গিফট","git":"গিট","github":"গিটহাব","glass":"গ্লাস","global":"গ্লোবাল","goal":"গোল","gold":"গোল্ড","good":"গুড","google":"গুগল","grade":"গ্রেড","graph":"গ্রাফ","green":"গ্রিন","grid":"গ্রিড","group":"গ্রুপ","guard":"গার্ড","guest":"গেস্ট","guide":"গাইড","hall":"হল","hardware":"হার্ডওয়্যার","head":"হেড","health":"হেলথ","hello":"হ্যালো","help":"হেল্প","high":"হাই","highway":"হাইওয়ে","history":"হিস্ট্রি","home":"হোম","hospital":"হাসপাতাল","host":"হোস্ট","hot":"হট","hotel":"হোটেল","hour":"আওয়ার","house":"হাউস","hub":"হাব","icon":"আইকন","idea":"আইডিয়া","image":"ইমেজ","import":"ইমপোর্ট","inbox":"ইনবক্স","index":"ইনডেক্স","india":"ইন্ডিয়া","info":"ইনফো","input":"ইনপুট","install":"ইনস্টল","institute":"ইনস্টিটিউট","insurance":"ইনস্যুরেন্স","internet":"ইন্টারনেট","interview":"ইন্টারভিউ","invoice":"ইনভয়েস","iphone":"আইফোন","issue":"ইস্যু","item":"আইটেম","java":"জাভা","javascript":"জাভাস্ক্রিপ্ট","job":"জব","join":"জয়েন","journal":"জার্নাল","judge":"জাজ","juice":"জুস","junior":"জুনিয়র","kernel":"কার্নেল","key":"কি","keyboard":"কিবোর্ড","kitchen":"কিচেন","kolkata":"কলকাতা","kubernetes":"কুবারনেটিস","lab":"ল্যাব","label":"লেবেল","language":"ল্যাঙ্গুয়েজ","laptop":"ল্যাপটপ","last":"লাস্ট","late":"লেট","launch":"লঞ্চ","layer":"লেয়ার","layout":"লেআউট","lead":"লিড","leader":"লিডার","league":"লিগ","level":"লেভেল","library":"লাইব্রেরি","license":"লাইসেন্স","life":"লাইফ","light":"লাইট","like":"লাইক","limit":"লিমিট","line":"লাইন","link":"লিংক","linux":"লিনাক্স","list":"লিস্ট","lite":"লাইট","live":"লাইভ","load":"লোড","loan":"লোন","local":"লোকাল","location":"লোকেশন","lock":"লক","log":"লগ","login":"লগইন","logo":"লোগো","london":"লন্ডন","loop":"লুপ","loss":"লস","lunch":"লাঞ্চ","machine":"মেশিন","mail":"মেইল","main":"মেইন","major":"মেজর","mall":"মল","manager":"ম্যানেজার","manual":"ম্যানুয়াল","map":"ম্যাপ","margin":"মার্জিন","mark":"মার্ক","market":"মার্কেট","marketing":"মার্কেটিং","mask":"মাস্ক","master":"মাস্টার","match":"ম্যাচ","matrix":"ম্যাট্রিক্স","max":"ম্যাক্স","media":"মিডিয়া","medical":"মেডিকেল","medicine":"মেডিসিন","meeting":"মিটিং","member":"মেম্বার","memory":"মেমোরি","menu":"মেনু","merge":"মার্জ","message":"মেসেজ","meter":"মিটার","method":"মেথড","metric":"মেট্রিক","metro":"মেট্রো","mic":"মাইক","micro":"মাইক্রো","microphone":"মাইক্রোফোন","microsoft":"মাইক্রোসফট","minute":"মিনিট","mirror":"মিরর","mission":"মিশন","mix":"মিক্স","mobile":"মোবাইল","mode":"মোড","model":"মডেল","modern":"মডার্ন","module":"মডিউল","money":"মানি","monitor":"মনিটর","month":"মান্থ","morning":"মর্নিং","motor":"মোটর","mouse":"মাউস","movie":"মুভি","music":"মিউজিক","name":"নেম","national":"ন্যাশনাল","net":"নেট","network":"নেটওয়ার্ক","neural":"নিউরাল","new":"নিউ","news":"নিউজ","next":"নেক্সট","night":"নাইট","node":"নোড","noise":"নয়েজ","normal":"নরমাল","note":"নোট","notebook":"নোটবুক","notice":"নোটিশ","number":"নাম্বার","nurse":"নার্স","object":"অবজেক্ট","offer":"অফার","office":"অফিস","officer":"অফিসার","offline":"অফলাইন","ok":"ওকে","okay":"ওকে","online":"অনলাইন","open":"ওপেন","opera":"অপেরা","option":"অপশন","order":"অর্ডার","output":"আউটপুট","package":"প্যাকেজ","packet":"প্যাকেট","page":"পেজ","panel":"প্যানেল","paper":"পেপার","park":"পার্ক","parking":"পার্কিং","part":"পার্ট","partner":"পার্টনার","party":"পার্টি","pass":"পাস","password":"পাসওয়ার্ড","paste":"পেস্ট","patch":"প্যাচ","path":"পাথ","patient":"পেশেন্ট","pattern":"প্যাটার্ন","pause":"পজ","pay":"পে","payment":"পেমেন্ট","peak":"পিক","pen":"পেন","percent":"পার্সেন্ট","period":"পিরিয়ড","permission":"পারমিশন","person":"পার্সন","personal":"পার্সোনাল","phase":"ফেজ","phone":"ফোন","photo":"ফটো","picture":"পিকচার","pilot":"পাইলট","pin":"পিন","pipeline":"পাইপলাইন","pitch":"পিচ","pixel":"পিক্সেল","plan":"প্ল্যান","plane":"প্লেন","plant":"প্ল্যান্ট","plate":"প্লেট","platform":"প্ল্যাটফর্ম","play":"প্লে","player":"প্লেয়ার","please":"প্লিজ","plugin":"প্লাগইন","plus":"প্লাস","pocket":"পকেট","podcast":"পডকাস্ট","point":"পয়েন্ট","police":"পুলিশ","policy":"পলিসি","pool":"পুল","pop":"পপ","port":"পোর্ট","portal":"পোর্টাল","post":"পোস্ট","poster":"পোস্টার","power":"পাওয়ার","practice":"প্র্যাকটিস","prefix":"প্রিফিক্স","premium":"প্রিমিয়াম","press":"প্রেস","preview":"প্রিভিউ","price":"প্রাইস","primary":"প্রাইমারি","prime":"প্রাইম","print":"প্রিন্ট","printer":"প্রিন্টার","priority":"প্রায়োরিটি","privacy":"প্রাইভেসি","private":"প্রাইভেট","prize":"প্রাইজ","pro":"প্রো","problem":"প্রবলেম","process":"প্রসেস","product":"প্রোডাক্ট","profile":"প্রোফাইল","profit":"প্রফিট","program":"প্রোগ্রাম","project":"প্রজেক্ট","prompt":"প্রম্পট","proof":"প্রুফ","protocol":"প্রোটোকল","proxy":"প্রক্সি","public":"পাবলিক","publish":"পাবলিশ","pulse":"পালস","push":"পুশ","python":"পাইথন","quality":"কোয়ালিটি","query":"কোয়েরি","queue":"কিউ","quick":"কুইক","quiz":"কুইজ","quota":"কোটা","quote":"কোট","radio":"রেডিও","rail":"রেল","railway":"রেলওয়ে","range":"রেঞ্জ","rank":"র‍্যাংক","rate":"রেট","rating":"রেটিং","ratio":"রেশিও","react":"রিঅ্যাক্ট","read":"রিড","reader":"রিডার","ready":"রেডি","real":"রিয়েল","receipt":"রিসিপ্ট","record":"রেকর্ড","red":"রেড","refresh":"রিফ্রেশ","refund":"রিফান্ড","region":"রিজিয়ন","register":"রেজিস্টার","release":"রিলিজ","reload":"রিলোড","remote":"রিমোট","render":"রেন্ডার","rent":"রেন্ট","repair":"রিপেয়ার","reply":"রিপ্লাই","report":"রিপোর্ট","repo":"রিপো","request":"রিকোয়েস্ট","research":"রিসার্চ","reset":"রিসেট","resort":"রিসোর্ট","response":"রেসপন্স","rest":"রেস্ট","restaurant":"রেস্টুরেন্ট","result":"রেজাল্ট","resume":"রিজিউম","return":"রিটার্ন","review":"রিভিউ","reward":"রিওয়ার্ড","ring":"রিং","risk":"রিস্ক","road":"রোড","robot":"রোবট","rocket":"রকেট","role":"রোল","room":"রুম","root":"রুট","round":"রাউন্ড","route":"রুট","router":"রাউটার","row":"রো","rule":"রুল","run":"রান","runtime":"রানটাইম","rust":"রাস্ট","safe":"সেফ","safety":"সেফটি","salary":"স্যালারি","sale":"সেল","sample":"স্যাম্পল","save":"সেভ","scale":"স্কেল","scan":"স্ক্যান","scanner":"স্ক্যানার","scene":"সিন","schedule":"শিডিউল","schema":"স্কিমা","school":"স্কুল","science":"সায়েন্স","scope":"স্কোপ","score":"স্কোর","screen":"স্ক্রিন","script":"স্ক্রিপ্ট","scroll":"স্ক্রল","search":"সার্চ","season":"সিজন","seat":"সিট","second":"সেকেন্ড","secret":"সিক্রেট","section":"সেকশন","sector":"সেক্টর","security":"সিকিউরিটি","seed":"সিড","select":"সিলেক্ট","self":"সেলফ","send":"সেন্ড","senior":"সিনিয়র","sense":"সেন্স","sensor":"সেন্সর","series":"সিরিজ","server":"সার্ভার","service":"সার্ভিস","session":"সেশন","set":"সেট","setting":"সেটিং","setup":"সেটআপ","share":"শেয়ার","sheet":"শিট","shell":"শেল","shift":"শিফট","ship":"শিপ","shobdo":"শব্দ","shop":"শপ","shopping":"শপিং","short":"শর্ট","shot":"শট","show":"শো","side":"সাইড","sign":"সাইন","signal":"সিগন্যাল","silent":"সাইলেন্ট","silver":"সিলভার","sim":"সিম","simple":"সিম্পল","single":"সিঙ্গেল","sir":"স্যার","site":"সাইট","size":"সাইজ","skill":"স্কিল","skip":"স্কিপ","slide":"স্লাইড","slot":"স্লট","slow":"স্লো","smart":"স্মার্ট","smartphone":"স্মার্টফোন","smoke":"স্মোক","smooth":"স্মুথ","snap":"স্ন্যাপ","social":"সোশ্যাল","socket":"সকেট","software":"সফটওয়্যার","solar":"সোলার","solid":"সলিড","solo":"সলো","solution":"সলিউশন","song":"সং","sorry":"সরি","sort":"সর্ট","sound":"সাউন্ড","source":"সোর্স","space":"স্পেস","span":"স্প্যান","speaker":"স্পিকার","special":"স্পেশাল","speech":"স্পিচ","speed":"স্পিড","split":"স্প্লিট","sponsor":"স্পনসর","sport":"স্পোর্ট","spot":"স্পট","spring":"স্প্রিং","sprint":"স্প্রিন্ট","square":"স্কয়ার","stack":"স্ট্যাক","stadium":"স্টেডিয়াম","staff":"স্টাফ","stage":"স্টেজ","standard":"স্ট্যান্ডার্ড","star":"স্টার","start":"স্টার্ট","startup":"স্টার্টআপ","state":"স্টেট","station":"স্টেশন","status":"স্ট্যাটাস","step":"স্টেপ","stock":"স্টক","stop":"স্টপ","storage":"স্টোরেজ","store":"স্টোর","story":"স্টোরি","stream":"স্ট্রিম","streaming":"স্ট্রিমিং","street":"স্ট্রিট","stress":"স্ট্রেস","string":"স্ট্রিং","student":"স্টুডেন্ট","studio":"স্টুডিও","study":"স্টাডি","style":"স্টাইল","submit":"সাবমিট","summary":"সামারি","summer":"সামার","super":"সুপার","support":"সাপোর্ট","survey":"সার্ভে","switch":"সুইচ","symbol":"সিম্বল","sync":"সিংক","system":"সিস্টেম","tab":"ট্যাব","table":"টেবিল","tablet":"ট্যাবলেট","tag":"ট্যাগ","talk":"টক","target":"টার্গেট","task":"টাস্ক","tax":"ট্যাক্স","taxi":"ট্যাক্সি","tea":"টি","teacher":"টিচার","team":"টিম","tech":"টেক","technology":"টেকনোলজি","telegram":"টেলিগ্রাম","telephone":"টেলিফোন","television":"টেলিভিশন","template":"টেমপ্লেট","tempo":"টেম্পো","tensor":"টেনসর","term":"টার্ম","terminal":"টার্মিনাল","test":"টেস্ট","text":"টেক্সট","thanks":"থ্যাংকস","theme":"থিম","theory":"থিওরি","thread":"থ্রেড","ticket":"টিকিট","tier":"টিয়ার","time":"টাইম","timer":"টাইমার","tip":"টিপ","title":"টাইটেল","today":"টুডে","toggle":"টগল","token":"টোকেন","tone":"টোন","tool":"টুল","top":"টপ","topic":"টপিক","torch":"টর্চ","total":"টোটাল","touch":"টাচ","tour":"ট্যুর","tower":"টাওয়ার","town":"টাউন","track":"ট্র্যাক","trade":"ট্রেড","traffic":"ট্রাফিক","train":"ট্রেন","training":"ট্রেনিং","transfer":"ট্রান্সফার","translate":"ট্রান্সলেট","transport":"ট্রান্সপোর্ট","travel":"ট্রাভেল","tree":"ট্রি","trend":"ট্রেন্ড","trial":"ট্রায়াল","trip":"ট্রিপ","truck":"ট্রাক","trust":"ট্রাস্ট","tube":"টিউব","tune":"টিউন","turbo":"টার্বো","tutorial":"টিউটোরিয়াল","type":"টাইপ","typescript":"টাইপস্ক্রিপ্ট","ultra":"আল্ট্রা","unicode":"ইউনিকোড","union":"ইউনিয়ন","unit":"ইউনিট","university":"ইউনিভার্সিটি","update":"আপডেট","upgrade":"আপগ্রেড","upload":"আপলোড","urgent":"আর্জেন্ট","url":"ইউআরএল","user":"ইউজার","value":"ভ্যালু","vector":"ভেক্টর","version":"ভার্সন","video":"ভিডিও","view":"ভিউ","virus":"ভাইরাস","visa":"ভিসা","vision":"ভিশন","visit":"ভিজিট","voice":"ভয়েস","volume":"ভলিউম","vote":"ভোট","voucher":"ভাউচার","wallet":"ওয়ালেট","ward":"ওয়ার্ড","warning":"ওয়ার্নিং","watch":"ওয়াচ","water":"ওয়াটার","wave":"ওয়েভ","weather":"ওয়েদার","web":"ওয়েব","webgpu":"ওয়েবজিপিইউ","website":"ওয়েবসাইট","week":"উইক","weekend":"উইকএন্ড","weight":"ওয়েট","welcome":"ওয়েলকাম","whatsapp":"হোয়াটসঅ্যাপ","white":"হোয়াইট","wifi":"ওয়াইফাই","window":"উইন্ডো","windows":"উইন্ডোজ","winner":"উইনার","winter":"উইন্টার","word":"ওয়ার্ড","work":"ওয়ার্ক","worker":"ওয়ার্কার","workshop":"ওয়ার্কশপ","world":"ওয়ার্ল্ড","youtube":"ইউটিউব","zero":"জিরো","zone":"জোন","zoom":"জুম"}
};

return { EN_BN_LEXICON };
})();
const PDATA = (() => {

// Auto-synced from shobdo/rules/phonology_v2.json; verified by tests/test_norm_and_phonology_v2.py
const PHONOLOGY_V2_DATA = {
  "version": 2,
  "tatsama_prefixes_1": ["বি","প্র","সু","কু","নি","দু","অ"],
  "tatsama_prefixes_2": ["অপ","উপ","অব","সম","সহ","বহু","পর","অনু","অভি","পরি","প্রতি","অতি","অধি"],
  "medial_o_words": ["ভারত","মহাভারত","গুজরাত","শরত","শরৎ","সুরত"],
  "compound_first_stems": ["ভারত","বাংলা","জন","মহান","মহা","আত্ম","গণ","রাজ","বিশ্ব","প্রধান","শাসন","স্থল","জল","আকাশ","নৌ","সেনা","অর্থ","সমাজ","ধর্ম","কর্ম","শিক্ষা","স্বাস্থ্য","বিজ্ঞান","প্রযুক্তি","পরিবেশ","সংবাদ","পত্র","রেল","ডাক","বিদ্যুৎ","কৃষি","শিল্প","বাণিজ্য","পররাষ্ট্র","স্বরাষ্ট্র","আইন","বিচার","পুলিশ","প্রতিরক্ষা","তথ্য","সংস্কৃতি","ক্রীড়া","যুব","মহিলা","শিশু","নগর","গ্রাম","জেলা","উপজেলা","বিভাগ","কেন্দ্র","জাতীয়","আন্তর্জাতিক","বহু","সর্ব","নব","পূর্ণ","অর্ধ","মুক্তি","স্বাধীনতা","ভাষা","সাহিত্য","ইতিহাস","ভূগোল","মানব","জীবন","মৃত্যু","জন্ম","দিন","রাত","সকাল","বিকাল","সন্ধ্যা","দেশ","বিদেশ","মাঠ","নদী","পাহাড়","সমুদ্র","বন","খাদ্য","বস্ত্র","চিকিৎসা","হাসপাতাল","বিদ্যালয়","সংসদ","নির্বাচন","কমিশন","মন্ত্রণালয়","রাষ্ট্র","সরকার","প্রশাসন","উন্নয়ন","পরিকল্পনা","গবেষণা","প্রশিক্ষণ","যোগাযোগ","পরিবহন","নিরাপত্তা","ব্যবসা"],
  "compound_second_stems": ["সচিব","মন্ত্রী","প্রধান","পতি","পাল","কাল","ভূমি","তন্ত্র","তন্ত্রী","স্বাস্থ্য","নিদর্শন","ব্যবস্থা","নীতি","শাস্ত্র","বিদ্যা","বিজ্ঞান","কেন্দ্র","ভবন","কার্যালয়","দপ্তর","মন্ত্রণালয়","অধিদপ্তর","পরিষদ","সভা","সমিতি","সংস্থা","সংগঠন","আন্দোলন","যুদ্ধ","সংগ্রাম","দিবস","উৎসব","মেলা","বাজার","বন্দর","স্টেশন","সড়ক","পথ","সেতু","ঘাট","পাড়া","নগর","পুর","গঞ্জ","গ্রাম","ক্ষেত্র","শালা","ঘর","বাড়ি","বিদ্যালয়","মহাবিদ্যালয়","বিশ্ববিদ্যালয়","পাঠাগার","জাদুঘর","হাসপাতাল","ক্লিনিক","বিভাগ","শাখা","কমিটি","কমিশন","বোর্ড","ব্যাঙ্ক","ব্যাংক","কোম্পানি","কারখানা","শিল্প","বাণিজ্য","অধিকার","কল্যাণ","উন্নয়ন","প্রকল্প","কর্মসূচি","পরিকল্পনা","প্রতিবেদন","সমীক্ষা","গবেষণা","প্রশিক্ষণ","পরীক্ষা","ফলাফল","পত্র","পত্রিকা","সংবাদ","মাধ্যম","যন্ত্র","চালক","কর্মী","অধিনায়ক","সেনাপতি","বিচারপতি","প্রজাতন্ত্রী","রাষ্ট্রপতি","প্রধানমন্ত্রী","মুখ্যমন্ত্রী","প্রতিমন্ত্রী","উপমন্ত্রী","মহাসচিব","কর্মকর্তা","কর্মচারী","নাগরিক","সদস্য"],
  "homographs": ["মত","কাল","কোন","জন","বল","পর","কর","ফল","চল","ধর","পড়","ঘর","মন","বন","ধন","বর","চোর","জোর","ভোর","দর","শত","গত","নত","হত","সত","নব","যুব","ভাল","গেল","হল","এল","কত","যত","তত","এত","কেন","যেন","হেন","বার","তের"],
  "loanword_final_clusters": [["র","ক"],["র","স"],["র","চ"],["র","ফ"],["ন","স"],["ন","চ"],["ক","স"],["ল","স"],["ল","ফ"]],
  "v2_to_v1_map": {"3":["a"],"I":["i"],"U":["u"],"@":["O"],"V":["a"],"A":["a"],"ai":["a","i"],"au":["a","u"],"ei":["e","i"],"f":["p","h"],"v":["b","h"],"T":["t","h"],"D":["d"],"z":["j"],"Z":["j"],"r\\":["r"],"W":["o"],"L":["l"],"oi~":["oi"],"ou~":["ou"],"<br>":["<sp>"]}
};

return { PHONOLOGY_V2_DATA };
})();
const NORM = (() => {
const { EN_BN_LEXICON } = LEX;
/**
 * 1:1 zero-dependency ESM mirror of shobdo_norm/ (10-stage deterministic Bangla normalizer).
 * Worker-safe (no window/document). License: Apache-2.0
 */


const BN_NUMS_0_99 = ("শূন্য এক দুই তিন চার পাঁচ ছয় সাত আট নয় দশ এগারো বারো তেরো চৌদ্দ পনেরো ষোলো সতেরো আঠারো উনিশ বিশ একুশ বাইশ তেইশ চব্বিশ পঁচিশ ছাব্বিশ সাতাশ আটাশ উনত্রিশ ত্রিশ একত্রিশ বত্রিশ তেত্রিশ চৌত্রিশ পঁয়ত্রিশ ছত্রিশ সাঁইত্রিশ আটত্রিশ উনচল্লিশ চল্লিশ একচল্লিশ বিয়াল্লিশ তেতাল্লিশ চুয়াল্লিশ পঁয়তাল্লিশ ছেচল্লিশ সাতচল্লিশ আটচল্লিশ উনপঞ্চাশ পঞ্চাশ একান্ন বায়ান্ন তিপ্পান্ন চুয়ান্ন পঞ্চান্ন ছাপ্পান্ন সাতান্ন আটান্ন উনষাট ষাট একষট্টি বাষট্টি তেষট্টি চৌষট্টি পঁয়ষট্টি ছেষট্টি সাতষট্টি আটষট্টি উনসত্তর সত্তর একাত্তর বাহাত্তর তিয়াত্তর চুয়াত্তর পঁচাত্তর ছিয়াত্তর সাতাত্তর আটাত্তর উনআশি আশি একাশি বিরাশি তিরাশি চুরাশি পঁচাশি ছিয়াশি সাতাশি আটাশি উননব্বই নব্বই একানব্বই বিরানব্বই তিরানব্বই চুরানব্বই পঁচানব্বই ছিয়ানব্বই সাতানব্বই আটানব্বই নিরানব্বই").split(" ");
const TATSAMA_ORDINALS = { 1: "প্রথম", 2: "দ্বিতীয়", 3: "তৃতীয়", 4: "চতুর্থ", 5: "পঞ্চম", 6: "ষষ্ঠ", 7: "সপ্তম", 8: "অষ্টম", 9: "নবম", 10: "দশম", 11: "একাদশ", 12: "দ্বাদশ", 13: "ত্রয়োদশ", 14: "চতুর্দশ", 15: "পঞ্চদশ", 16: "ষোড়শ", 17: "সপ্তদশ", 18: "অষ্টাদশ", 19: "ঊনবিংশ", 20: "বিংশ" };
const DATE_ORDINALS = { 1: "পহেলা", 2: "দোসরা", 3: "তেসরা", 4: "চৌঠা", 5: "পাঁচই", 6: "ছয়ই", 7: "সাতই", 8: "আটই", 9: "নয়ই", 10: "দশই", 11: "এগারোই", 12: "বারোই", 13: "তেরোই", 14: "চৌদ্দই", 15: "পনেরোই", 16: "ষোলোই", 17: "সতেরোই", 18: "আঠারোই", 19: "উনিশে", 20: "বিশে", 21: "একুশে", 22: "বাইশে", 23: "তেইশে", 24: "চব্বিশে", 25: "পঁচিশে", 26: "ছাব্বিশে", 27: "সাতাশে", 28: "আটাশে", 29: "উনত্রিশে", 30: "ত্রিশে", 31: "একত্রিশে" };
const MONTH_NAMES = { 1: "জানুয়ারি", 2: "ফেব্রুয়ারি", 3: "মার্চ", 4: "এপ্রিল", 5: "মে", 6: "জুন", 7: "জুলাই", 8: "আগস্ট", 9: "সেপ্টেম্বর", 10: "অক্টোবর", 11: "নভেম্বর", 12: "ডিসেম্বর" };

const ALL_MONTHS = [...Object.values(MONTH_NAMES), "বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন", "কার্তিক", "অগ্রহায়ণ", "পৌষ", "মাঘ", "ফাল্গুন", "চৈত্র"].sort((a, b) => b.length - a.length);
const ZWJ = "\u200d", ZWNJ = "\u200c", RY_SEQ = "র" + ZWJ + "\u09cdয", INVISIBLE_CONTROL_RE = /[\ufeff\u200b\u200e\u200f\u202a-\u202e\u2066-\u2069]/g;

const toAsciiDigits = (s) => s.replace(/[০-৯]/g, (d) => String(d.charCodeAt(0) - 0x09e6));
const digitsToBangla = (s) => [...toAsciiDigits(s)].filter((ch) => ch >= "0" && ch <= "9").map((d) => BN_NUMS_0_99[Number(d)]).join(" ");
function numberToBangla(n) {
  if (n < 0) return "মাইনাস " + numberToBangla(-n);
  if (n < 100) return BN_NUMS_0_99[n];
  const parts = [];
  for (const [unit, name] of [[10000000, "কোটি"], [100000, "লক্ষ"], [1000, "হাজার"], [100, "শো"]]) {
    if (n >= unit) { const q = Math.floor(n / unit); n %= unit; parts.push(unit === 100 && q < 10 ? BN_NUMS_0_99[q] + "শো" : numberToBangla(q) + " " + name); }
  }
  if (n > 0) parts.push(BN_NUMS_0_99[n]);
  return parts.join(" ");
}
const ordinalToBangla = (n, form = "tatsama") => form === "date" ? (DATE_ORDINALS[n] || numberToBangla(n) + "শে") : (form === "tatsama" && TATSAMA_ORDINALS[n]) ? TATSAMA_ORDINALS[n] : numberToBangla(n) + "তম";
function yearToBangla(year, centuryStyle = true) {
  if (centuryStyle && year >= 1100 && year <= 1999) { const head = BN_NUMS_0_99[Math.floor(year / 100)] + "শো", rem = year % 100; return rem === 0 ? head : `${head} ${BN_NUMS_0_99[rem]}`; }
  return numberToBangla(year);
}
function decimalToBangla(intStr, fracStr) {
  const iClean = toAsciiDigits(intStr).replace(/,/g, "");
  return `${iClean ? numberToBangla(Number(iClean)) : "শূন্য"} দশমিক ${digitsToBangla(toAsciiDigits(fracStr))}`;
}

const CURRENCIES = { "৳": ["টাকা", "পয়সা"], "Tk.": ["টাকা", "পয়সা"], "Tk": ["টাকা", "পয়সা"], "BDT": ["টাকা", "পয়সা"], "₹": ["রুপি", "পয়সা"], "Rs.": ["রুপি", "পয়সা"], "Rs": ["রুপি", "পয়সা"], "$": ["ডলার", "সেন্ট"], "USD": ["ডলার", "সেন্ট"], "€": ["ইউরো", "সেন্ট"], "£": ["পাউন্ড", "পেন্স"] };
const UNITS = [["°সে", "ডিগ্রি সেলসিয়াস"], ["°C", "ডিগ্রি সেলসিয়াস"], ["°F", "ডিগ্রি ফারেনহাইট"], ["°ফা", "ডিগ্রি ফারেনহাইট"], ["°", "ডিগ্রি"], ["কি.মি.", "কিলোমিটার"], ["কিমি", "কিলোমিটার"], ["km", "কিলোমিটার"], ["কে.জি.", "কিলোগ্রাম"], ["কেজি", "কিলোগ্রাম"], ["kg", "কিলোগ্রাম"], ["মি.লি.", "মিলিলিটার"], ["মিলি", "মিলিলিটার"], ["ml", "মিলিলিটার"], ["সে.মি.", "সেন্টিমিটার"], ["সেমি", "সেন্টিমিটার"], ["cm", "সেন্টিমিটার"], ["মি.মি.", "মিলিমিটার"], ["mm", "মিলিমিটার"], ["টিবি", "টেরাবাইট"], ["TB", "টেরাবাইট"], ["জিবি", "গিগাবাইট"], ["GB", "গিগাবাইট"], ["এমবি", "মেগাবাইট"], ["MB", "মেগাবাইট"], ["কেবি", "কিলোবাইট"], ["KB", "কিলোবাইট"], ["মি.", "মিটার"]];
const ABBREVS = [["খ্রি.পূ.", "খ্রিষ্টপূর্ব"], ["বি.দ্র.", "বিশেষ দ্রষ্টব্য"], ["অধ্যা.", "অধ্যাপক"], ["ক্যাপ্ট.", "ক্যাপ্টেন"], ["অ্যাড.", "অ্যাডভোকেট"], ["ইঞ্জি.", "ইঞ্জিনিয়ার"], ["ব্রি.", "ব্রিগেডিয়ার"], ["খ্রি.", "খ্রিষ্টাব্দ"], ["প্রো.", "প্রফেসর"], ["ডা.", "ডাক্তার"], ["মোঃ", "মোহাম্মদ"], ["মো.", "মোহাম্মদ"], ["লি.", "লিমিটেড"], ["পৃ.", "পৃষ্ঠা"], ["মে.", "মেজর"], ["নং.", "নম্বর"], ["নং", "নম্বর"], ["ড.", "ডক্টর"]];
const UNIT_MAP = Object.fromEntries(UNITS), ABBREV_MAP = Object.fromEntries(ABBREVS);
const LTS_DIGRAPHS = [["tion", "শন"], ["sion", "শন"], ["sh", "শ"], ["ch", "চ"], ["th", "থ"], ["ph", "ফ"], ["kh", "খ"], ["gh", "ঘ"], ["bh", "ভ"], ["dh", "ধ"], ["ng", "ং"], ["ck", "ক"], ["qu", "কু"], ["ee", "ই"], ["oo", "উ"], ["ai", "আই"], ["au", "অ"], ["ea", "ই"], ["ou", "আউ"], ["ow", "আউ"], ["oy", "অয়"], ["oi", "অয়"]];
const LTS_CONS = { b: "ব", c: "ক", d: "ড", f: "ফ", g: "গ", h: "হ", j: "জ", k: "ক", l: "ল", m: "ম", n: "ন", p: "প", q: "ক", r: "র", s: "স", t: "ট", v: "ভ", w: "ও", x: "ক্স", y: "ই", z: "জ" };
const LTS_VOWEL_IND = { a: "অ্যা", e: "এ", i: "ই", o: "ও", u: "উ" }, LTS_VOWEL_SIGN = { a: "\u09be", e: "\u09c7", i: "\u09bf", o: "\u09cb", u: "\u09c1" };
const escRe = (s) => s.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
const spellAcronym = (token) => [...token].filter((c) => /[A-Za-z]/.test(c)).map((c) => EN_BN_LEXICON.letters[c.toUpperCase()] || c).join(" ");

function latinToBanglaLts(word) {
  const w = word.toLowerCase(); if (!w) return "";
  const out = []; let i = 0, lastIsCons = false;
  while (i < w.length) {
    let matched = false;
    for (const [dg, bn] of LTS_DIGRAPHS) {
      if (w.startsWith(dg, i)) {
        if ((dg === "ee" || dg === "oo" || dg === "ea") && lastIsCons) { out.push(dg !== "oo" ? "\u09bf" : "\u09c1"); lastIsCons = false; }
        else { out.push(bn); lastIsCons = ["sh", "ch", "th", "ph", "kh", "gh", "bh", "dh", "ck"].includes(dg); }
        i += dg.length; matched = true; break;
      }
    }
    if (matched) continue;
    const ch = w[i];
    if (LTS_VOWEL_IND[ch]) {
      if (ch === "e" && i === w.length - 1 && w.length > 2) { i++; lastIsCons = false; continue; }
      out.push(lastIsCons ? LTS_VOWEL_SIGN[ch] : LTS_VOWEL_IND[ch]); lastIsCons = false;
    } else if (LTS_CONS[ch]) { out.push(ch === "c" && i + 1 < w.length && "eiy".includes(w[i + 1]) ? "স" : LTS_CONS[ch]); lastIsCons = !["w", "y", "x"].includes(ch); }
    i++;
  }
  return out.join("") || spellAcronym(word);
}

function expandLatinToken(tok) {
  if (EN_BN_LEXICON.acronyms_word[tok]) return EN_BN_LEXICON.acronyms_word[tok];
  if (/^[A-Z]{2,6}$/.test(tok)) return spellAcronym(tok);
  const low = tok.toLowerCase();
  if (EN_BN_LEXICON.words[low]) return EN_BN_LEXICON.words[low];
  if (low.endsWith("s") && low.length > 3 && EN_BN_LEXICON.words[low.slice(0, -1)]) return EN_BN_LEXICON.words[low.slice(0, -1)] + "স";
  if (tok.length === 1) return EN_BN_LEXICON.letters[tok.toUpperCase()] || tok;
  return latinToBanglaLts(tok);
}

const composeNukta = (s) => s.replace(/\u09a1\u09bc/g, "\u09dc").replace(/\u09a2\u09bc/g, "\u09dd").replace(/\u09af\u09bc/g, "\u09df");
function expandCurrency(sym, intPart, fracPart, scale) {
  const [major, minor] = CURRENCIES[sym], iVal = Number(toAsciiDigits(intPart).replace(/,/g, ""));
  if (scale) return `${fracPart ? decimalToBangla(intPart, fracPart) : numberToBangla(iVal)} ${scale} ${major}`;
  if (!fracPart) return `${numberToBangla(iVal)} ${major}`;
  const fAscii = toAsciiDigits(fracPart);
  if (fAscii.length <= 2) { const fVal = Number(fAscii.padEnd(2, "0")); return fVal === 0 ? `${numberToBangla(iVal)} ${major}` : `${numberToBangla(iVal)} ${major} ${numberToBangla(fVal)} ${minor}`; }
  return `${decimalToBangla(intPart, fracPart)} ${major}`;
}

const D = "[০-৯0-9]", DG = "[০-৯0-9]+(?:,[০-৯0-9]+)*", NB = "(?<![^\\s(\\[{])";
const PHONE_BD_RE = new RegExp(`(?<![০-৯0-9])(\\+?(?:৮৮|88))?(?:০১|01)[৩-৯3-9]${D}{2}[-\\s]?${D}{6}(?![০-৯0-9])`, "g");
const PHONE_INTL_RE = new RegExp(`(?<!\\S)\\+(${D}{1,3})[-\\s]?(${D}{3,5})[-\\s]?(${D}{4,8})(?![০-৯0-9])`, "g");
const PHONE_ZERO_LONG_RE = new RegExp(`(?<![০-৯0-9])(?:০|0)${D}{9,14}(?![০-৯0-9])`, "g");
const CURR_PREFIX_RE = new RegExp(`(${NB}-)?(৳|₹|\\$|€|£|Tk\\.|Tk|BDT|Rs\\.|Rs|USD)\\s*(${DG})(?:\\.(${D}+))?(?:\\s*(কোটি|লক্ষ|লাখ|হাজার|মিলিয়ন|বিলিয়ন))?`, "g");
const CURR_POSTFIX_RE = new RegExp(`(${NB}-)?(${DG})(?:\\.(${D}+))?\\s*(৳|BDT|USD)(?!\\w)`, "g");
const TIME_RE = new RegExp(`(?<![০-৯0-9])(${D}{1,2}):(${D}{2})(?::(${D}{2}))?(?:\\s*(AM|PM|am|pm))?(?![০-৯0-9A-Za-z])`, "g");
const DATE_ISO_RE = new RegExp(`(?<![০-৯0-9])(?<![০-৯0-9][/-])(${D}{4})([/-])(${D}{1,2})\\2(${D}{1,2})(?![০-৯0-9]|[/-][০-৯0-9])`, "g");
const DATE_NUM_RE = new RegExp(`(?<![০-৯0-9])(${D}{1,2})[/-](${D}{1,2})[/-](${D}{4})(?![০-৯0-9])`, "g");
const DATE_ORD_RE = new RegExp(`(?<![০-৯0-9])(${D}{1,2})(লা|রা|ঠা|ই|শে)(?=\\s|$|[।|,?!])`, "g");
const YEAR_AFTER_MONTH_RE = new RegExp(`(${ALL_MONTHS.map(escRe).join("|")})\\s+(${D}{4})(?![০-৯0-9])`, "g");
const YEAR_BEFORE_SAL_RE = new RegExp(`(?<![০-৯0-9])(${D}{4})\\s+(সাল|সালে|সালের|খ্রি\\.|খ্রিষ্টাব্দ)`, "g");
const PCT_RE = new RegExp(`(${NB}-)?(${DG}(?:\\.${D}+)?)\\s*%`, "g");
const RANGE_RE = new RegExp(`(?<![০-৯0-9+A-Za-z])(${D}+)[-\u2013](${D}+)(?![০-৯0-9A-Za-z])`, "g");
const UNIT_RE = new RegExp(`(${DG}(?:\\.${D}+)?)\\s*(${UNITS.map(([k]) => escRe(k)).join("|")})(?![A-Za-z\\u0980-\\u09FF])`, "g");
const ABBREV_RE = new RegExp(`(?<![\\u0980-\\u09FF])(${ABBREVS.map(([k]) => escRe(k)).join("|")})(?=\\s|$|[।|,?!])`, "g");
const DECIMAL_RE = new RegExp(`(${NB}-)?(?<![০-৯0-9])(${DG})\\.(${D}+)(?![০-৯0-9])`, "g");
const FRACTION_RE = new RegExp(`(${NB}-)?(?<![০-৯0-9])(${D}+)\\/(${D}+)(?![০-৯0-9])`, "g");
const TATSAMA_ORD_RE = new RegExp(`(?<![০-৯0-9])(${D}{1,2})(ম|য়|র্থ|ষ্ঠ|শ)(?=\\s|$|[।|,?!])`, "g");
const TOMO_ORD_RE = new RegExp(`(?<![০-৯0-9])(${D}+)তম(?=\\s|$|[।|,?!])`, "g");
const NEG_NUM_RE = new RegExp(`${NB}-(${DG})(?=\\s|$|[।|,?!)\\]}])`, "g");
const CARDINAL_RE = new RegExp(`(?<![০-৯0-9])(${DG})(?![০-৯0-9])`, "g");
const DOTTED_ACRONYM_RE = /\b(?:[A-Za-z]\.){2,6}/g, LATIN_BN_HYPHEN_RE = /\b([A-Za-z]{2,})-([\u0980-\u09FF]+)/g;
const ALNUM_SPLIT_RE = /(?<![A-Za-z০-৯0-9])([A-Za-z]+)-?([0-9০-৯]+)(?![A-Za-z০-৯0-9])|(?<![A-Za-z০-৯0-9])([0-9০-৯]+)-?([A-Za-z]+)(?![A-Za-z০-৯0-9])/g, LATIN_TOKEN_RE = /\b[A-Za-z]+\b/g;

function normalizeText(text, { expandLatin = true, yearCenturyStyle = true } = {}, trace = null) {
  const sub = (str, re, stage, fn) => str.replace(re, (...a) => { const m = a[0], rep = fn(...a); if (rep !== m) trace?.push({ stage, src: m, dst: rep }); return rep; });
  let out = composeNukta(String(text ?? "").replace(INVISIBLE_CONTROL_RE, "").normalize("NFC")).replace(/।।/g, "॥").replace(/\|\|/g, "॥");
  if (out.includes(ZWJ) || out.includes(ZWNJ)) out = out.replaceAll(RY_SEQ, "\uE000").replaceAll(ZWJ, "").replaceAll(ZWNJ, "").replaceAll("\uE000", RY_SEQ);

  const phFn = (m) => (m.startsWith("+") ? "প্লাস " : "") + digitsToBangla(m);
  for (const re of [PHONE_BD_RE, PHONE_INTL_RE, PHONE_ZERO_LONG_RE]) out = sub(out, re, "phone", phFn);
  out = sub(out, CURR_PREFIX_RE, "currency", (_m, neg, sym, iP, fP, sc) => (neg ? "মাইনাস " : "") + expandCurrency(sym, iP, fP || null, sc || null));
  out = sub(out, CURR_POSTFIX_RE, "currency", (_m, neg, iP, fP, sym) => (neg ? "মাইনাস " : "") + expandCurrency(sym, iP, fP || null, null));
  out = sub(out, TIME_RE, "time", (_m, h, min, sec, ap) => {
    const p = [`${numberToBangla(Number(toAsciiDigits(h)))}টা`], mm = Number(toAsciiDigits(min)), ss = sec ? Number(toAsciiDigits(sec)) : 0;
    if (mm > 0) p.push(numberToBangla(mm)); if (ss > 0) p.push(`${numberToBangla(ss)} সেকেন্ড`); if (ap) p.push(ap.toUpperCase() === "AM" ? "এ এম" : "পি এম");
    return p.join(" ");
  });
  out = sub(out, DATE_ISO_RE, "date", (m, y, _s, mo, d) => { const yy = Number(toAsciiDigits(y)), mm = Number(toAsciiDigits(mo)), dd = Number(toAsciiDigits(d)); return (yy < 1000 || yy > 2999 || mm < 1 || mm > 12 || dd < 1 || dd > 31) ? m : `${ordinalToBangla(dd, "date")} ${MONTH_NAMES[mm]} ${yearToBangla(yy, yearCenturyStyle)}`; });
  out = sub(out, DATE_NUM_RE, "date", (m, d, mo, y) => { const dd = Number(toAsciiDigits(d)), mm = Number(toAsciiDigits(mo)), yy = Number(toAsciiDigits(y)); return (dd < 1 || dd > 31 || mm < 1 || mm > 12) ? m : `${ordinalToBangla(dd, "date")} ${MONTH_NAMES[mm]} ${yearToBangla(yy, yearCenturyStyle)}`; });
  out = sub(out, DATE_ORD_RE, "date_ordinal", (m, d) => { const dd = Number(toAsciiDigits(d)); return (dd < 1 || dd > 31) ? m : ordinalToBangla(dd, "date"); });
  out = sub(out, YEAR_AFTER_MONTH_RE, "year", (m, mon, y) => { const yy = Number(toAsciiDigits(y)); return (yy < 1000 || yy > 2199) ? m : `${mon} ${yearToBangla(yy, yearCenturyStyle)}`; });
  out = sub(out, YEAR_BEFORE_SAL_RE, "year", (m, y, suf) => { const yy = Number(toAsciiDigits(y)); return (yy < 1000 || yy > 2199) ? m : `${yearToBangla(yy, yearCenturyStyle)} ${suf}`; });
  out = sub(out, PCT_RE, "percent", (_m, neg, raw) => `${neg ? "মাইনাস " : ""}${raw.includes(".") ? decimalToBangla(...raw.split(".")) : numberToBangla(Number(toAsciiDigits(raw).replace(/,/g, "")))} শতাংশ`);
  out = sub(out, RANGE_RE, "range", (_m, a, b) => `${numberToBangla(Number(toAsciiDigits(a)))} থেকে ${numberToBangla(Number(toAsciiDigits(b)))}`);
  out = sub(out, UNIT_RE, "unit", (_m, num, u) => `${num} ${UNIT_MAP[u]}`);
  out = sub(out, ABBREV_RE, "abbrev", (_m, ab) => ABBREV_MAP[ab]);
  out = sub(out, DECIMAL_RE, "decimal", (_m, neg, a, b) => (neg ? "মাইনাস " : "") + decimalToBangla(a, b));
  out = sub(out, FRACTION_RE, "fraction", (_m, neg, a, b) => `${neg ? "মাইনাস " : ""}${numberToBangla(Number(toAsciiDigits(a)))} বাই ${numberToBangla(Number(toAsciiDigits(b)))}`);
  out = sub(out, TATSAMA_ORD_RE, "ordinal", (m, d) => { const n = Number(toAsciiDigits(d)); return (n < 1 || n > 20) ? m : ordinalToBangla(n, "tatsama"); });
  out = sub(out, TOMO_ORD_RE, "ordinal", (_m, d) => `${numberToBangla(Number(toAsciiDigits(d)))}তম`);
  out = sub(out, NEG_NUM_RE, "negative", (_m, d) => `মাইনাস ${numberToBangla(Number(toAsciiDigits(d).replace(/,/g, "")))}`);
  if (expandLatin) {
    out = sub(out, DOTTED_ACRONYM_RE, "latin_acronym", (m) => spellAcronym(m.replace(/\./g, "")));
    out = sub(out, LATIN_BN_HYPHEN_RE, "latin_bn_suffix", (_m, lat, bn) => `${expandLatinToken(lat)} ${bn}`);
    out = sub(out, ALNUM_SPLIT_RE, "alphanumeric", (_m, w1, n1, n2, w2) => w1 !== undefined ? `${expandLatinToken(w1)} ${numberToBangla(Number(toAsciiDigits(n1)))}` : `${numberToBangla(Number(toAsciiDigits(n2)))} ${expandLatinToken(w2)}`);
    out = sub(out, LATIN_TOKEN_RE, "latin", (m) => expandLatinToken(m));
  }
  out = sub(out, CARDINAL_RE, "cardinal", (_m, raw) => { const a = toAsciiDigits(raw), c = a.replace(/,/g, ""); return !a.includes(",") && c.length > 12 ? digitsToBangla(c) : numberToBangla(Number(c)); });
  return composeNukta(out).replace(/\s+/g, " ").trim();
}

return { normalizeText };
})();
const PHON = (() => {
const { normalizeText } = NORM; const { PHONOLOGY_V2_DATA } = PDATA;
/**
 * 1:1 JavaScript port of shobdo_voice/text.py: Standard Colloquial Bengali phonological front-end (v1 + v2.0).
 * Worker-safe (no window/document). License: Apache-2.0
 */




const PAD = "<pad>", BOS = "<bos>", EOS = "<eos>", SP = "<sp>", UNK = "<unk>", DANDA = "|", DOUBLE_DANDA = "||";
const SPECIALS = [PAD, BOS, EOS, SP, UNK], PUNCTUATION = [",", "?", "!", DANDA, DOUBLE_DANDA];
const ORAL_VOWELS = ["O", "o", "a", "i", "u", "e", "E", "oi", "ou"], NASAL_VOWELS = ["O~", "o~", "a~", "i~", "u~", "e~", "E~"], VOWELS = [...ORAL_VOWELS, ...NASAL_VOWELS];
const CONSONANTS = ["k", "g", "N", "c", "j", "w", "q", "R", "t", "d", "n", "p", "b", "m", "y", "r", "l", "S", "s", "h"], PHONES = [...VOWELS, ...CONSONANTS];
const SYMBOLS_V1 = [...SPECIALS, ...PUNCTUATION, ...PHONES], SYMBOLS = SYMBOLS_V1, SYMBOL_TO_ID = Object.fromEntries(SYMBOLS_V1.map((s, i) => [s, i]));
const EN_VOWELS_V2 = ["I", "U", "@", "3", "V", "A", "ai", "au", "ei"], EN_CONSONANTS_V2 = ["f", "v", "T", "D", "z", "Z", "r\\", "W", "L"], EXTRA_V2 = ["oi~", "ou~", "<br>"];
const SYMBOLS_V2 = [...SYMBOLS_V1, ...EN_VOWELS_V2, ...EN_CONSONANTS_V2, ...EXTRA_V2], SYMBOL_TO_ID_V2 = Object.fromEntries(SYMBOLS_V2.map((s, i) => [s, i]));
const VOWELS_V2 = [...VOWELS, ...EN_VOWELS_V2, "oi~", "ou~"], CONSONANTS_V2 = [...CONSONANTS, ...EN_CONSONANTS_V2], PHONES_V2 = [...VOWELS_V2, ...CONSONANTS_V2];
const VOWEL_SET = new Set(VOWELS), VOWEL_SET_V2 = new Set(VOWELS_V2), CONSONANT_SET = new Set(CONSONANTS_V2), PHONE_SET = new Set(PHONES), PHONE_SET_V2 = new Set(PHONES_V2);
const NASAL_VOWEL_MAP = { O: "O~", o: "o~", a: "a~", i: "i~", u: "u~", e: "e~", E: "E~" }, NASAL_VOWEL_MAP_V2 = { ...NASAL_VOWEL_MAP, oi: "oi~", ou: "ou~" };

const HASANTA = "\u09cd", NUKTA = "\u09bc", CHANDRABINDU = "\u0981", ANUSVARA = "\u0982", VISARGA = "\u0983", KHANDA_TA = "\u09ce", ZWJ = "\u200d", ZWNJ = "\u200c", RY_SEQ = "র" + ZWJ + HASANTA + "য";
const IND_V = { "অ": ["O"], "আ": ["a"], "ই": ["i"], "ঈ": ["i"], "উ": ["u"], "ঊ": ["u"], "ঋ": ["r", "i"], "এ": ["e"], "ঐ": ["oi"], "ও": ["o"], "ঔ": ["ou"] };
const V_SIGNS = { "\u09be": ["a"], "\u09bf": ["i"], "\u09c0": ["i"], "\u09c1": ["u"], "\u09c2": ["u"], "\u09c3": ["r", "i"], "\u09c7": ["e"], "\u09c8": ["oi"], "\u09cb": ["o"], "\u09cc": ["ou"], "\u09d7": ["ou"] };
const C_MAP = { "ক": ["k", false], "খ": ["k", true], "গ": ["g", false], "ঘ": ["g", true], "ঙ": ["N", false], "চ": ["c", false], "ছ": ["c", true], "জ": ["j", false], "ঝ": ["j", true], "ঞ": ["n", false], "ট": ["w", false], "ঠ": ["w", true], "ড": ["q", false], "ঢ": ["q", true], "ণ": ["n", false], "ত": ["t", false], "থ": ["t", true], "দ": ["d", false], "ধ": ["d", true], "ন": ["n", false], "প": ["p", false], "ফ": ["p", true], "ব": ["b", false], "ভ": ["b", true], "ম": ["m", false], "য": ["j", false], "র": ["r", false], "ল": ["l", false], "শ": ["S", false], "ষ": ["S", false], "স": ["S", false], "হ": ["h", false], "\u09dc": ["R", false], "\u09dd": ["R", true], "\u09df": ["y", false] };
const compN = (s) => s.replace(/\u09a1\u09bc/g, "\u09dc").replace(/\u09a2\u09bc/g, "\u09dd").replace(/\u09af\u09bc/g, "\u09df");
const TAT_1 = new Set(PHONOLOGY_V2_DATA.tatsama_prefixes_1.map(compN)), TAT_2 = new Set(PHONOLOGY_V2_DATA.tatsama_prefixes_2.map(compN)), MED_O = new Set(PHONOLOGY_V2_DATA.medial_o_words.map(compN));
const CMP_1 = [...new Set(PHONOLOGY_V2_DATA.compound_first_stems.map(compN))].sort((a, b) => b.length - a.length), CMP_2 = new Set(PHONOLOGY_V2_DATA.compound_second_stems.map(compN)), HOMO = new Set(PHONOLOGY_V2_DATA.homographs.map(compN));
const LOAN_CL = new Set(PHONOLOGY_V2_DATA.loanword_final_clusters.map((c) => c.join("+"))), V2_TO_V1 = Object.fromEntries(Object.entries(PHONOLOGY_V2_DATA.v2_to_v1_map).map(([k, v]) => [SYMBOL_TO_ID_V2[k], v.map((s) => SYMBOL_TO_ID[s])]));
const FIN_O = new Set(["ছোট", "বড়", "ভাল", "কাল", "কোন", "মত", "কত", "যত", "তত", "শত", "গত", "নত", "হত", "মৃত", "হৃত", "কৃত", "ধৃত", "সত", "দৃঢ়", "গূঢ়", "প্রিয়", "শ্রেয়", "নব", "যুব", "শুভ", "তব", "মম", "পর", "দর", "হল", "গেল", "এল", "কর", "বল", "চল", "ধর", "পড়", "শোন", "দেখ", "জান", "মান", "আন", "রাখ", "থাক", "ভালো", "কালো", "কোনো", "মতো", "বার", "তের", "চৌদ্দ", "পনের", "ষোল", "সতের", "আঠার", "উনিশ", "দুটো", "তিনটে", "এত", "ওত", "যেন", "কেন", "হেন", "মেন", "নিজ"].map(compN));
const MONO_O = new Set(["মন", "বন", "জন", "ধন", "ক্ষণ", "গুণ", "পুণ্য", "চোখ", "লোক", "রোগ", "শোক", "ভোগ", "যোগ", "বোধ", "ক্রোধ", "লোভ", "ক্ষোভ", "দোষ", "রোষ", "ঘোষ", "পোষ", "ভোর", "চোর", "জোর", "ডোর", "মোর", "তোর", "ঘোর", "ছোট", "বড়", "কোন", "হল", "মতো", "মত", "কত", "যত", "তত", "এত"].map(compN));
const AE_PRE = ["এক", "এখন", "এমন", "এত", "এলাকা", "একা", "একে", "একটা", "একটি", "একজন", "কেন", "যেন", "হেন", "দেখা", "দেখে", "খেলা", "খেলে", "লেখা", "লেখে", "বেলা", "মেলা", "ফেলা", "চেনা", "চেনে", "গেল", "গেলা", "ভেলা", "ঠেলা", "কেমন", "যেমন", "তেমন", "সেমন", "বেশি", "বেশ", "নেতা", "নেওয়া", "দেওয়া", "হেলা", "সেকেলে", "এবার", "এভাবে", "এখানে", "এখনো", "এখনই", "একদম"].map(compN);
const M_KEEP = new Set(["ক", "গ", "ঙ", "ট", "ণ", "ন", "ম", "ল"]), B_KEEP = new Set(["গ", "ম", "ব"]), S_DENT = new Set(["ত", "থ", "ন", "র", "ল"]), S_STOP = new Set(["ট", "ঠ", "প", "ফ", "ক", "খ"]);
const MARKS = { "।": DANDA, "|": DANDA, ".": DANDA, "॥": DOUBLE_DANDA, ",": ",", ";": ",", ":": ",", "…": ",", "\u2013": ",", "\u2014": ",", "-": ",", "?": "?", "!": "!" };
const BN_NUMS = ("শূন্য এক দুই তিন চার পাঁচ ছয় সাত আট নয় দশ এগারো বারো তেরো চৌদ্দ পনেরো ষোলো সতেরো আঠারো উনিশ বিশ একুশ বাইশ তেইশ চব্বিশ পঁচিশ ছাব্বিশ সাতাশ আটাশ উনত্রিশ ত্রিশ একত্রিশ বত্রিশ তেত্রিশ চৌত্রিশ পঁয়ত্রিশ ছত্রিশ সাঁইত্রিশ আটত্রিশ উনচল্লিশ চল্লিশ একচল্লিশ বিয়াল্লিশ তেতাল্লিশ চুয়াল্লিশ পঁয়তাল্লিশ ছেচল্লিশ সাতচল্লিশ আটচল্লিশ উনপঞ্চাশ পঞ্চাশ একান্ন বায়ান্ন তিপ্পান্ন চুয়ান্ন পঞ্চান্ন ছাপ্পান্ন সাতান্ন আটান্ন উনষাট ষাট একষট্টি বাষট্টি তেষট্টি চৌষট্টি পঁয়ষট্টি ছেষট্টি সাতষট্টি আটষট্টি উনসত্তর সত্তর একাত্তর বাহাত্তর তিয়াত্তর চুয়াত্তর পঁচাত্তর ছিয়াত্তর সাতাত্তর আটাত্তর উনআশি আশি একাশি বিরাশি তিরাশি চুরাশি পঁচাশি ছিয়াশি সাতাশি আটাশি উননব্বই নব্বই একানব্বই বিরানব্বই তিরানব্বই চুরানব্বই পঁচানব্বই ছিয়ানব্বই সাতানব্বই আটানব্বই নিরানব্বই").split(" ");

function numberToBangla(n) {
  if (n < 0) return "মাইনাস " + numberToBangla(-n); if (n < 100) return BN_NUMS[n]; const ps = [];
  for (const [u, nm] of [[10000000, "কোটি"], [100000, "লক্ষ"], [1000, "হাজার"], [100, "শো"]]) if (n >= u) { const q = Math.floor(n / u); n %= u; ps.push(u === 100 && q < 10 ? BN_NUMS[q] + "শো" : numberToBangla(q) + " " + nm); }
  if (n > 0) ps.push(BN_NUMS[n]); return ps.join(" ");
}
function normalizeBangla(text) {
  let out = compN(text.normalize("NFC")).replace(/।।/g, "॥").replace(/\|\|/g, "॥").replaceAll(RY_SEQ, "\uE000").replace(new RegExp(`[${ZWJ}${ZWNJ}]`, "g"), "").replace(/\uE000/g, RY_SEQ);
  out = out.replace(/[০-৯0-9]+/g, (m) => { const a = m.replace(/[০-৯]/g, (d) => String(d.charCodeAt(0) - 0x09e6)); return a.length > 9 ? [...a].map((d) => BN_NUMS[Number(d)]).join(" ") : numberToBangla(Number(a)); });
  return compN(out).replace(/['"`´‘’‚‛“”„‟«»‹›()[\]{}]/g, "").replace(/\s+/g, " ").trim();
}
function validateSchemaIds(ids, expS = 1) { const lim = expS === 1 ? SYMBOLS_V1.length : SYMBOLS_V2.length; for (const tid of ids) if (tid < 0 || tid >= lim) throw new Error(expS === 1 && tid < SYMBOLS_V2.length ? "Checkpoint expects schema=1 (46 symbols); pass schema=1 or projectV2ToV1()" : `Token ID ${tid} out of range for schema=${expS} (vocab=${lim})`); }
function projectV2ToV1(ids) { const o = []; for (const tid of ids) { if (tid >= 0 && tid < SYMBOLS_V1.length) o.push(tid); else if (V2_TO_V1[tid]) o.push(...V2_TO_V1[tid]); else throw new Error(`Unknown schema=2 token ID: ${tid}`); } return o; }

function segmentAksharas(word) {
  const units = [], unknown = [], n = word.length;
  for (let i = 0; i < n; ) {
    const ch = word[i];
    if (word.startsWith(RY_SEQ, i)) { const s = i; i += 4; let vs = null, ns = false; if (i < n && V_SIGNS[word[i]]) { vs = word[i]; i++; } if (i < n && word[i] === CHANDRABINDU) { ns = true; i++; } units.push({ kind: "C", consonants: ["র", "য"], vowelSign: vs, hasantaEnd: false, nasal: ns, rySpecial: true, raw: word.slice(s, i) }); }
    else if (IND_V[ch]) { const s = i; i++; let ns = false; if (i < n && word[i] === CHANDRABINDU) { ns = true; i++; } units.push({ kind: "V", letter: ch, consonants: [], vowelSign: null, hasantaEnd: false, nasal: ns, rySpecial: false, raw: word.slice(s, i) }); }
    else if (C_MAP[ch]) { const s = i, cs = [ch]; i++; let he = false, vs = null, ns = false; while (i < n && word[i] === HASANTA) { if (i + 1 < n && C_MAP[word[i + 1]]) { cs.push(word[i + 1]); i += 2; } else { he = true; i++; break; } } if (!he && i < n && V_SIGNS[word[i]]) { vs = word[i]; i++; } if (i < n && word[i] === CHANDRABINDU) { ns = true; i++; } if (i < n && word[i] === NUKTA) i++; units.push({ kind: "C", consonants: cs, vowelSign: vs, hasantaEnd: he, nasal: ns, rySpecial: false, raw: word.slice(s, i) }); }
    else if (ch === KHANDA_TA || ch === ANUSVARA || ch === VISARGA) { units.push({ kind: ch === KHANDA_TA ? "K" : ch === ANUSVARA ? "M" : "H", consonants: [], vowelSign: null, hasantaEnd: true, nasal: false, rySpecial: false, raw: ch }); i++; }
    else if (ch === CHANDRABINDU) { if (units.length) units[units.length - 1].nasal = true; i++; }
    else if (ch === ZWJ || ch === ZWNJ || ch === NUKTA || ch === "\u09f7" || ch === "\u09fa") i++;
    else { const cp = String.fromCodePoint(word.codePointAt(i)); unknown.push(cp); units.push({ kind: "U", consonants: [], vowelSign: null, hasantaEnd: false, nasal: false, rySpecial: false, raw: cp }); i += cp.length; }
  }
  return { units, unknown };
}
const emit1 = (l, sc, lS) => (sc === 2 && l === "ফ") ? ["f"] : (lS && l === "স") ? ["s"] : (() => { const [b, a] = C_MAP[l]; return a ? [b, "h"] : [b]; })();
const emitC = (l, nx = null, ctx = true, sc = 1, lS = false) => (!nx && !ctx) ? (() => { const [b, a] = C_MAP[l]; return a ? [b, "h"] : [b]; })() : (ctx && nx && (((l === "স" || l === "শ") && S_DENT.has(nx)) || (l === "স" && S_STOP.has(nx)))) ? ["s"] : (ctx && nx && C_MAP[l][1] && nx !== "র" && nx !== "ল") ? [sc === 2 && l === "ফ" ? "f" : C_MAP[l][0]] : emit1(l, sc, lS);
const nasV = (a, sc = 1) => { const m = sc === 2 ? NASAL_VOWEL_MAP_V2 : NASAL_VOWEL_MAP; for (let i = a.length - 1; i >= 0; i--) if (m[a[i]]) { a[i] = m[a[i]]; return true; } return false; };
const hasHiV = (u) => Boolean(u && ((u.kind === "V" && ["ই", "ঈ", "উ", "ঊ", "ঋ"].includes(u.letter)) || (u.kind === "C" && ["\u09bf", "\u09c0", "\u09c1", "\u09c2", "\u09c3"].includes(u.vowelSign))));
const hasKshaGya = (u) => Boolean(u && u.kind === "C" && u.consonants.length >= 2 && ((u.consonants[0] === "ক" && u.consonants[1] === "ষ") || (u.consonants[0] === "জ" && u.consonants[1] === "ঞ")));
const splitCmp = (w) => { if (w.length < 4) return null; for (const f of CMP_1) if (w.length > f.length + 1 && w.startsWith(f) && CMP_2.has(w.slice(f.length))) return [f, w.slice(f.length)]; return null; };
const isLoanW = (w, us) => w.includes("\u09cdয\u09be") || w.includes(RY_SEQ) || (us.some((u) => u.kind === "C" && u.consonants.includes("ফ")) && us.some((u) => u.kind === "C" && u.consonants.length === 1 && u.consonants[0] === "স")) || (() => { const lu = us[us.length - 1]; return Boolean(lu?.kind === "C" && lu.consonants.length >= 2 && (["ট", "ঠ", "ড", "ঢ"].includes(lu.consonants[lu.consonants.length - 1]) || LOAN_CL.has(lu.consonants.join("+")))); })();
const isLoanFin = (cs, w) => cs.length >= 2 && (["ট", "ঠ", "ড", "ঢ"].includes(cs[cs.length - 1]) || LOAN_CL.has(cs.join("+")) || (cs.length === 2 && cs[0] === "ঙ" && cs[1] === "ক" && w.includes("\u09cdয\u09be")));
const tatBlk = (us, i) => us.length >= 4 && ((i === 1 && (TAT_2.has(us[0].raw + us[1].raw) || TAT_1.has(us[0].raw))) || (i === 2 && TAT_2.has(us[0].raw + us[1].raw)));
function weightsForPhones(ps, sc = 1) {
  const vs = sc === 2 ? VOWEL_SET_V2 : VOWEL_SET, vP = []; for (let i = 0; i < ps.length; i++) if (vs.has(ps[i])) vP.push(i);
  const w = new Array(ps.length).fill(0); for (let s = 0; s < vP.length; s++) { const vI = vP[s], nv = s + 1 < vP.length ? vP[s + 1] : ps.length; let cd = 0; for (let k = vI + 1; k < nv; k++) if (CONSONANT_SET.has(ps[k]) && ps[k] !== "h") cd++; w[vI] = (s === 0 || cd >= 2 || (s === vP.length - 1 && cd >= 1)) ? 2 : 1; }
  return w;
}
function analyzeStem(word, mode = "phonological", trace = null, { rules = "v2", schema = 1 } = {}) {
  const { units, unknown } = segmentAksharas(word); if (!units.length) return { phones: [], weights: [], unknown };
  const isP = mode === "phonological", isV2 = rules === "v2" && isP, loan = isV2 ? isLoanW(word, units) : false, vset = schema === 2 ? VOWEL_SET_V2 : VOWEL_SET;
  const phones = [], vRecs = [], nU = units.length, isFinO = FIN_O.has(word), isMono = MONO_O.has(word), isAe = AE_PRE.some((p) => word === p || (p.length >= 3 && word.startsWith(p)));
  let prevDrop = false;
  for (let i = 0; i < nU; i++) {
    const u = units[i], iF = i === 0, iL = i === nU - 1, nx = i + 1 < nU ? units[i + 1] : null, pv = i > 0 ? units[i - 1] : null;
    if (u.kind === "U" || u.kind === "K" || u.kind === "M") { if (u.kind === "U") phones.push(UNK); else if (u.kind === "K") { phones.push("t"); trace?.push({ unit: u.raw, rule: "khanda_ta", detail: "ৎ -> coda /t/ (no schwa)" }); } else phones.push("N"); prevDrop = false; continue; }
    if (u.kind === "H") { prevDrop = false; if (isP && nx?.kind === "C" && nx.consonants.length) { const [b] = C_MAP[nx.consonants[0]]; phones.push(b); trace?.push({ unit: u.raw, rule: "visarga_gemination", detail: `ঃ geminates following /${b}/` }); } else phones.push("h"); continue; }
    if (u.kind === "V") {
      prevDrop = false; let vs = [...IND_V[u.letter]], vo = "ind_v"; const enc = iL && !iF && (u.letter === "ই" || u.letter === "ও");
      if (isP) { if (u.letter === "অ" && ((nx && (hasHiV(nx) || hasKshaGya(nx))) || isMono)) { vs = ["o"]; trace?.push({ unit: u.raw, rule: "vowel_harmony", detail: "অ -> /o/ before high vowel or ক্ষ/জ্ঞ" }); } else if (u.letter === "এ" && iF && isAe && !hasHiV(nx)) { vs = ["E"]; vo = "ae_lower"; trace?.push({ unit: u.raw, rule: "ae_lowering", detail: "এ -> /æ/ (open front lowering)" }); } }
      if (u.nasal) nasV(vs, schema); for (const p of vs) { phones.push(p); if (vset.has(p)) vRecs.push([phones.length - 1, Boolean((nx && (nx.kind === "K" || nx.kind === "M")) || (nx?.kind === "C" && nx.consonants.length >= 2)), vo, i, enc]); }
      continue;
    }
    const cs = u.consonants; let vsign = u.vowelSign, nasal = u.nasal, gemPrevN = false, fAe = false, em = [];
    const iyaFin = isV2 && iL && !iF && cs.length === 1 && cs[0] === "\u09df" && vsign === null && !u.hasantaEnd && pv?.kind === "C" && pv.vowelSign === "\u09c0";
    if (mode === "naive") for (let ci = 0; ci < cs.length; ci++) em.push(...emitC(cs[ci], cs[ci + 1] || null, false, 1, false));
    else if (cs.length === 1 && cs[0] === "\u09df" && (vsign !== null || iyaFin) && phones.length && vset.has(phones[phones.length - 1])) trace?.push({ unit: u.raw, rule: "intervocalic_y_hiatus", detail: "silent intervocalic orthographic য় glide" });
    else if (cs.length === 1) em = emit1(cs[0], schema, isV2 && cs[0] === "স" && loan && (iL || iF || !nx));
    else if (u.rySpecial) { em = ["r", "y"]; if (vsign === null || vsign === "\u09be") fAe = true; trace?.push({ unit: u.raw, rule: "ry_cluster", detail: "র‍্য -> /r y æ/" }); }
    else if (cs.length === 2 && cs[0] === "ক" && cs[1] === "ষ") { em = iF ? ["k", "h"] : ["k", "k", "h"]; trace?.push({ unit: u.raw, rule: iF ? "ksha_initial" : "ksha_medial", detail: iF ? "initial ক্ষ -> /kʰ/" : "medial ক্ষ -> geminate /kkʰ/" }); }
    else if (cs.length === 3 && cs[0] === "ক" && cs[1] === "ষ" && (cs[2] === "ম" || cs[2] === "য")) { em = ["k", "k", "h"]; if (cs[2] === "ম") nasal = true; trace?.push({ unit: u.raw, rule: cs[2] === "ম" ? "kshma" : "kshya", detail: cs[2] === "ম" ? "ক্ষ্ম -> /kkʰ/ + nasalization" : "ক্ষ্য -> /kkʰ/" }); }
    else if (cs.length === 2 && cs[0] === "জ" && cs[1] === "ঞ") { em = iF ? ["g"] : ["g", "g"]; if (iF && vsign === "\u09be") fAe = true; nasal = true; trace?.push({ unit: u.raw, rule: iF ? "gya_initial" : "gya_medial", detail: iF ? "initial জ্ঞ -> /gæ̃/" : "medial জ্ঞ -> geminate /gg/ + nasalization" }); }
    else if (cs.length === 2 && cs[0] === "হ" && cs[1] === "ম") { em = ["m", "m", "h"]; trace?.push({ unit: u.raw, rule: "hma", detail: "হ্ম -> /mmʰ/" }); }
    else if (cs.length === 2 && cs[0] === "হ" && cs[1] === "য") { if (iF) { em = ["h"]; if (vsign === null || vsign === "\u09be") fAe = true; trace?.push({ unit: u.raw, rule: "hya_initial", detail: "initial হ্য -> /hæ/" }); } else { em = ["j", "j", "h"]; trace?.push({ unit: u.raw, rule: "hya", detail: "হ্য -> /dʒdʒʰ/" }); } }
    else if (cs.length === 2 && cs[0] === "হ" && (cs[1] === "ন" || cs[1] === "ণ" || cs[1] === "ল")) { const k = cs[1] === "ল" ? "l" : "n"; em = [k, k, "h"]; trace?.push({ unit: u.raw, rule: k === "l" ? "hla" : "hna", detail: k === "l" ? "হ্ল -> /llʰ/" : `হ\u09cd${cs[1]} -> /nnʰ/` }); }
    else if (cs.length === 2 && cs[0] === "ষ" && cs[1] === "ণ") em = ["S", "n"];
    else if (cs.length === 2 && cs[1] === "য" && cs[0] !== "র") { const c0 = cs[0]; if (iF) { em = emit1(c0, schema, false); if (vsign === null || vsign === "\u09be") { if ((isV2 ? vsign === null : true) && hasHiV(nx)) { vsign = "\u09c7"; trace?.push({ unit: u.raw, rule: "jophola_initial_raised", detail: `initial ${c0}্য before high vowel -> /e/` }); } else { fAe = true; trace?.push({ unit: u.raw, rule: "jophola_initial_ae", detail: `initial ${c0}্য -> /æ/` }); } } } else if (pv?.hasantaEnd) { em = emit1(c0, schema, false); trace?.push({ unit: u.raw, rule: "jophola_post_coda", detail: `post-coda ${c0}্য -> non-geminate` }); } else { const [b, a] = C_MAP[c0]; em = a ? [b, b, "h"] : [b, b]; trace?.push({ unit: u.raw, rule: "jophola_geminate", detail: `medial ${c0}্য -> geminate /${b}${b}/` }); } }
    else if (cs.length === 2 && (cs[1] === "ব" || cs[1] === "ম") && cs[0] !== "র") { const c0 = cs[0], isM = cs[1] === "ম", phN = isM ? "mophola" : "bophola"; if (iF) { em = emit1(c0, schema, false); if (isM) nasal = true; trace?.push({ unit: u.raw, rule: `${phN}_initial`, detail: isM ? `initial ${c0}্ম -> silent ম + nasalization` : `initial ${c0}্ব -> silent ব` }); } else if (isM ? M_KEEP.has(c0) : (B_KEEP.has(c0) || (c0 === "দ" && word.startsWith("উদ")))) em = [...emit1(c0, schema, false), isM ? "m" : "b"]; else if (pv?.hasantaEnd) { em = emit1(c0, schema, false); if (isM) nasal = true; trace?.push({ unit: u.raw, rule: `${phN}_post_coda`, detail: `post-coda ${u.raw} -> non-geminate` }); } else { const [b, a] = C_MAP[c0]; em = a ? [b, b, "h"] : [b, b]; if (isM) { nasal = true; gemPrevN = true; } trace?.push({ unit: u.raw, rule: `${phN}_geminate`, detail: isM ? `medial ${c0}্ম -> geminate /${b}${b}/ + nasalization` : `medial ${c0}্ব -> geminate /${b}${b}/` }); } }
    else { let ec = cs; if (cs.length >= 3 && (cs[cs.length - 1] === "য" || (cs[cs.length - 1] === "ব" && !B_KEEP.has(cs[cs.length - 2])))) { if (cs[cs.length - 1] === "য" && iF && (vsign === null || vsign === "\u09be")) fAe = true; ec = cs.slice(0, -1); } for (let ci = 0; ci < ec.length; ci++) em.push(...emitC(ec[ci], ec[ci + 1] || null, true, schema, isV2 && loan && ec[ci] === "স")); }
    phones.push(...em);
    let vs = [], vo = "vsign";
    if (u.hasantaEnd) vs = []; else if (fAe) { vs = ["E"]; vo = "force_ae"; } else if (vsign !== null) { vs = [...V_SIGNS[vsign]]; if (isP && vsign === "\u09c7" && iF && isAe && !hasHiV(nx)) { vs = ["E"]; vo = "ae_lower"; trace?.push({ unit: u.raw, rule: "ae_lowering", detail: "ে -> /æ/ (front-low stem)" }); } } else if (!isP) { vs = ["O"]; vo = "inherent"; }
    else {
      vo = "inherent"; let drop = false, raise = false;
      if (iL && !iF) {
        if (iyaFin) { raise = true; trace?.push({ unit: u.raw, rule: "tatsama_final_iya", detail: "kept final /o/ in -ঈয় suffix" }); }
        else if (cs.length >= 2) { if (isV2 && isLoanFin(cs, word)) { drop = true; trace?.push({ unit: u.raw, rule: "loanword_cluster_final_drop", detail: `dropped final schwa on loanword cluster ${u.raw}` }); } else { raise = true; trace?.push({ unit: u.raw, rule: "final_schwa_kept_conjunct", detail: "kept final /o/ after consonant cluster or visarga" }); } }
        else if (pv?.kind === "H") { raise = true; trace?.push({ unit: u.raw, rule: "final_schwa_kept_conjunct", detail: "kept final /o/ after consonant cluster or visarga" }); }
        else if (cs.length === 1 && cs[0] === "হ") raise = true;
        else if (isV2 && nU >= 3 && ((cs.length === 1 && cs[0] === "ত" && pv?.kind === "C" && (pv.vowelSign === "\u09bf" || (pv.consonants.length === 1 && pv.consonants[0] === "হ" && pv.vowelSign === null))) || (cs.length === 1 && (cs[0] === "ম" || cs[0] === "র") && pv?.kind === "C" && pv.consonants.length === 1 && pv.consonants[0] === "ত" && pv.vowelSign === null) || (nU >= 4 && cs.length === 1 && cs[0] === "\u09df" && pv?.kind === "C" && pv.consonants.length === 1 && pv.consonants[0] === "ম" && pv.vowelSign === null))) { raise = true; trace?.push({ unit: u.raw, rule: "tatsama_final_o_suffix", detail: `kept final /o/ on tatsama suffix ${u.raw}` }); }
        else if (isFinO) { raise = true; trace?.push({ unit: u.raw, rule: "final_schwa_lexical", detail: `kept final /o/ in lexicalized '${word}'` }); }
        else { drop = true; trace?.push({ unit: u.raw, rule: "schwa_deletion_final", detail: cs.length === 1 && cs[0] === "\u09df" && pv?.kind === "C" && pv.vowelSign === null ? "dropped word-final schwa after য়" : `অ-লোপ: dropped word-final schwa on ${u.raw}` }); }
      } else if (i === nU - 2 && !iF && cs.length === 1 && cs[0] !== "হ" && (!pv || pv.kind !== "H") && nx?.kind === "V" && (nx.letter === "ও" || nx.letter === "ই")) { drop = true; trace?.push({ unit: u.raw, rule: "schwa_deletion_enclitic", detail: `অ-লোপ: dropped schwa before enclitic ${nx.letter}` }); }
      else if (!iF && !iL) { const pHV = pv !== null && !pv.hasantaEnd && (pv.kind === "V" || pv.kind === "C") && !prevDrop, lu = units[nU - 1], gLE = nx && nx.vowelSign === "\u09c7" && !["দ", "ক", "ছ", "ব", "ল"].includes(nx.consonants[0]) && (i === nU - 2 || (i === nU - 3 && lu.kind === "C" && lu.consonants.length === 1 && lu.consonants[0] === "র" && lu.vowelSign === null)); if (cs.length === 1 && pHV && nx?.kind === "C" && nx.consonants.length === 1 && nx.vowelSign !== null && !(isV2 && tatBlk(units, i)) && nU >= 3 && ((i === 1 && (pv.kind === "V" || pv.vowelSign !== null || nU >= 4 || (["\u09c7", "\u09bf", "\u09cb"].includes(nx.vowelSign) && (nx.consonants[0] === "ছ" || (["র", "ল", "\u09dc"].includes(cs[0]) && ["ত", "ব", "ল"].includes(nx.consonants[0])))))) || (i >= 2 && !gLE))) { drop = true; trace?.push({ unit: u.raw, rule: "schwa_deletion_medial", detail: `অ-লোপ: dropped medial schwa in ${u.raw}` }); } }
      if (!drop) {
        if (nx && (hasHiV(nx) || hasKshaGya(nx))) { raise = true; trace?.push({ unit: u.raw, rule: "vowel_harmony", detail: `স্বরসঙ্গতি: ${u.raw} অ -> /o/ before high vowel/ক্ষ/জ্ঞ` }); }
        else if (iF && cs.length >= 2 && cs[1] === "র") { raise = true; trace?.push({ unit: u.raw, rule: "rphola_raise_o", detail: `initial র-ফলা raises ${u.raw} অ -> /o/` }); }
        else if (iF && isMono) { raise = true; trace?.push({ unit: u.raw, rule: "lexical_raise_o", detail: `raised অ -> /o/ in '${word}'` }); }
        else if (isV2 && !iF && !iL && ((nx && (nx.kind === "V" || (nx.kind === "C" && nx.vowelSign !== null))) || MED_O.has(word))) { raise = true; trace?.push({ unit: u.raw, rule: "tatsama_medial_raise_o", detail: `retained non-initial open অ -> /o/ in ${u.raw}` }); }
        else if (!iF && iL) raise = true;
        vs = raise ? ["o"] : ["O"];
      }
    }
    if (isP && !vs.length && cs.length === 1 && C_MAP[cs[0]][1] && !(isV2 && cs[0] === "ফ")) { phones.pop(); trace?.push({ unit: u.raw, rule: "coda_deaspiration", detail: `coda deaspiration on ${u.raw}` }); }
    prevDrop = !vs.length && !u.hasantaEnd;
    if (nasal && vs.length) nasV(vs, schema); else if ((nasal || gemPrevN) && !vs.length) nasV(phones, schema);
    for (const p of vs) { phones.push(p); if (vset.has(p)) vRecs.push([phones.length - 1, Boolean((nx && (nx.kind === "K" || nx.kind === "M")) || (nx?.kind === "C" && nx.consonants.length >= 2)), vo, i, false]); }
  }
  if (isV2 && vRecs.length >= 2) {
    const hi = new Array(vRecs.length).fill(false); let seen = false;
    for (let si = vRecs.length - 1; si >= 0; si--) { const [vI, , , , enc] = vRecs[si]; hi[si] = seen; if (!enc && ["i", "u", "i~", "u~"].includes(phones[vI])) seen = true; else if (phones[vI] !== "e" && phones[vI] !== "e~") seen = false; }
    for (let si = vRecs.length - 2; si >= 0; si--) { const [vI, , org] = vRecs[si], [nI, , , , nE] = vRecs[si + 1], cur = phones[vI], nxt = phones[nI]; if (si === 0 && org === "inherent" && (cur === "O" || cur === "O~") && ((!nE && ["i", "u", "i~", "u~"].includes(nxt)) || ((nxt === "e" || nxt === "e~") && hi[si]))) { phones[vI] = cur.endsWith("~") ? "o~" : "o"; trace?.push({ unit: word, rule: "regressive_verb_harmony", detail: "post-deletion syllable harmony O -> /o/" }); } else if (si === 0 && org === "ae_lower" && (cur === "E" || cur === "E~") && hi[si]) { phones[vI] = cur.endsWith("~") ? "e~" : "e"; trace?.push({ unit: word, rule: "ae_harmony_cancel", detail: "high vowel cancels front lowering E -> /e/" }); } }
  }
  const weights = new Array(phones.length).fill(0);
  for (let si = 0; si < vRecs.length; si++) { const [vI, cl] = vRecs[si], nv = si + 1 < vRecs.length ? vRecs[si + 1][0] : phones.length; let cd = 0; for (let k = vI + 1; k < nv; k++) if (CONSONANT_SET.has(phones[k]) && phones[k] !== "h") cd++; weights[vI] = (cl || si === 0 || cd >= 2 || (si === vRecs.length - 1 && cd >= 1)) ? 2 : 1; }
  return { phones, weights, unknown };
}
function wordToPhonemes(rawWord, mode = "phonological", trace = null, { rules = "v2", schema = 1 } = {}) {
  const word = compN(rawWord);
  if (rules === "v2" && mode === "phonological") { const sp = splitCmp(word); if (sp) { trace?.push({ unit: word, rule: "compound_split", detail: `compound split: ${sp[0]} + ${sp[1]}` }); const l = analyzeStem(sp[0], mode, trace, { rules, schema }), r = analyzeStem(sp[1], mode, trace, { rules, schema }); return { phones: [...l.phones, ...r.phones], weights: [...l.weights, ...r.weights], unknown: [...l.unknown, ...r.unknown] }; } }
  return analyzeStem(word, mode, trace, { rules, schema });
}
const PIECE_RE = /(\s+|[।|.॥,;:…\u2013\u2014\-?!])/, HYPH_RE = /(?<=[^\s-])-(?=[^\s-])/g;
function phonemize(text, mode = "phonological", { rules = "v2", schema = 1, normalize = false, g2pFallback = null } = {}) {
  if (schema !== 1 && schema !== 2) throw new Error(`Unsupported schema=${schema}; expected 1 or 2`);
  let cl = normalize ? normalizeText(text).replace(/[()[\]{}]+/g, " ").replace(/['"`´‘’‚‛“”„‟«»‹›()[\]{}]/g, "").replace(/\s+/g, " ").trim() : normalizeBangla(text);
  if (!cl) throw new Error("nothing to pronounce"); if (rules === "v2") cl = cl.replace(HYPH_RE, " ");
  const s2i = schema === 2 ? SYMBOL_TO_ID_V2 : SYMBOL_TO_ID, pset = schema === 2 ? PHONE_SET_V2 : PHONE_SET, symbols = [BOS], weights = [0], unknown = [], pcs = cl.split(PIECE_RE).filter(Boolean);
  for (let i = 0; i < pcs.length; i++) {
    const pc = pcs[i];
    if (/^\s+$/.test(pc)) { const l = symbols[symbols.length - 1]; if (l !== BOS && l !== SP && l !== "<br>" && !PUNCTUATION.includes(l)) { symbols.push(SP); weights.push(0); } }
    else if (MARKS[pc]) { const t = MARKS[pc]; if (symbols[symbols.length - 1] === SP) { symbols.pop(); weights.pop(); } const l = symbols[symbols.length - 1]; if (l !== t && l !== BOS) { symbols.push(t); weights.push(0); } }
    else {
      let fb = false;
      if (g2pFallback && (HOMO.has(pc) || (!splitCmp(pc) && segmentAksharas(pc).units.length >= 5))) { const c = g2pFallback(pc, pcs.slice(Math.max(0, i - 4), i).join("").trim(), pcs.slice(i + 1, i + 5).join("").trim()); if (Array.isArray(c) && c.length && c.every((s) => s2i[s] !== undefined)) { symbols.push(...c); weights.push(...weightsForPhones(c, schema)); fb = true; } }
      if (!fb) { const r = wordToPhonemes(pc, mode, null, { rules, schema }); unknown.push(...r.unknown); if (r.phones.length) { symbols.push(...r.phones); weights.push(...r.weights); } }
    }
  }
  if (symbols[symbols.length - 1] === SP) { symbols.pop(); weights.pop(); } symbols.push(EOS); weights.push(0);
  if (!symbols.some((s) => pset.has(s))) throw new Error("nothing to pronounce");
  return { symbols, ids: symbols.map((s) => s2i[s] ?? s2i[UNK]), weights, unknown };
}
function splitUtterances(text, maxTokens = 200, { rules = "v2", normalize = true } = {}) {
  const raw = text.trim(); if (!raw) return []; const chunks = [], tLen = (s) => { try { return phonemize(s, "phonological", { rules, normalize }).ids.length; } catch { return 0; } }; let cur = [];
  for (const s of raw.split(/(?<=[।|?!॥])\s+/).map((x) => x.trim()).filter(Boolean)) {
    if (tLen(s) > maxTokens) { if (cur.length) { chunks.push(cur.join(" ")); cur = []; } for (const cl of s.split(/(?<=[,;:])\s+/).map((c) => c.trim()).filter(Boolean)) { if (tLen(cl) <= maxTokens) { chunks.push(cl); continue; } let buf = []; for (const w of cl.split(/\s+/)) { if (buf.length && tLen([...buf, w].join(" ")) > maxTokens) { chunks.push(buf.join(" ")); buf = [w]; } else buf.push(w); } if (buf.length) chunks.push(buf.join(" ")); } continue; }
    if (cur.length && tLen([...cur, s].join(" ")) > maxTokens) { chunks.push(cur.join(" ")); cur = [s]; } else cur.push(s);
  }
  if (cur.length) chunks.push(cur.join(" ")); return chunks;
}


function traceText(text, { rules = "v2", schema = 1, normalize = false } = {}) {
  const cl = normalize ? normalizeText(text).replace(/[()[\]{}]+/g, " ").replace(/['"`´‘’‚‛“”„‟«»‹›()[\]{}]/g, "").replace(/\s+/g, " ").trim() : normalizeBangla(text), words = [];
  for (const pc of (rules === "v2" ? cl.replace(HYPH_RE, " ") : cl).split(PIECE_RE)) { if (!pc || /^\s+$/.test(pc) || MARKS[pc]) continue; const rl = [], ph = wordToPhonemes(pc, "phonological", rl, { rules, schema }), nv = wordToPhonemes(pc, "naive", null, { rules, schema }); words.push({ word: pc, naive: nv.phones, phonological: ph.phones, weights: ph.weights, changed: ph.phones.join(" ") !== nv.phones.join(" "), rules: rl, unknown: ph.unknown }); }
  const full = phonemize(text, "phonological", { rules, schema, normalize }); return { normalized: cl, symbols: full.symbols, weights: full.weights, words };
}

return { phonemize, splitUtterances };
})();

// What the app asks for: one entry per sentence, with the model's numbers.
function motaTokens(text) {
  const options = { rules: "v2", schema: 2, normalize: true };
  return PHON.splitUtterances(text, 200, options).map((part) => {
    try {
      const p = PHON.phonemize(part, "phonological", options);
      return { ids: p.ids, weights: p.weights };
    } catch (e) {
      return null;
    }
  }).filter(Boolean);
}
if (typeof module !== "undefined") module.exports = { motaTokens };