package hcdc.mangarin.ipt101_hash_logo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NewsRepository {

    private static final List<NewsItem> ALL = new ArrayList<>();
    private static final Map<Integer, List<String>> COMMENTS = new HashMap<>();

    static {
        // Story 0
        ALL.add(new NewsItem(0,
                "Kadayawan Festival 2026: A successful celebration of culture and heritage",
                "Culture",
                "Davao News Network",
                "Kadayawan Festival Report",
                "2 hours ago",
                "Davao City and regional communities continue to celebrate local heritage, innovation, and vibrant community culture.\n\n"
              + "Key highlights include cultural showcases, athletic milestones, educational initiatives, and sustainable city projects.\n\n"
              + "Stay tuned to Hash for live updates and breaking coverage as events unfold throughout the week.",
                R.drawable.kadayawan_festival_2026,
                null));

        // Story 1
        ALL.add(new NewsItem(1,
                "Valorant EWC 2026 Viewership Drops 45.6%: Why It Happened",
                "Esports",
                "Sample Author",
                "Sample Source",
                "5 hours ago",
                "The Valorant EWC 2026 viewership saw a notable shift compared to previous international tournaments.\n\n"
              + "Analysts point to scheduling overlaps, platform distribution shifts, and regional team match results as key factors influencing the audience numbers.\n\n"
              + "Esports organizations are evaluating community feedback to optimize future tournament schedules.",
                R.drawable.valorant_ewc_viewership,
                null));

        // Story 2
        ALL.add(new NewsItem(2,
                "Dizon: Ongoing flood control probe never targeting Davao City",
                "Government",
                "Sun Star Davao Digital",
                "SunStar Davao",
                "Oct 4, 2026, 9:09 AM",
                "Public Works and Highways Secretary Vince Dizon rejected claims aimed at Davao City. He said the flood control probe does not single out the city. He spoke to reporters during his September 28 visit to a riverside community in Bangkal, Davao City.\n\n"
              + "Dizon said the investigation follows an order from President Ferdinand R. Marcos Jr. to pursue anomalous flood control projects wherever the evidence leads. He pointed to the jailing of the President's own cousin as proof of the order.\n\n"
              + "He said the same process applies in Taguig, Davao, Iloilo, Cebu, and Bulacan. Ombudsman Crispin Remulla, he said, counts almost 200 investigations across the country. Dizon told reporters nobody should describe the effort as aimed at one place, since each case differs. Any report from any area triggers a new investigation.\n\n"
              + "During the same visit, Dizon inspected flood control work at the Taal Bailey Bridge section of the Talomo River. He faulted earlier officials for weak river defenses. Those defenses left the community badly hit during the July 24 flash flood. He said he did not understand why the earlier work stopped and suggested reporters ask the former officials.\n\n"
              + "On his earlier inspection on July 28, Dizon saw one dike section standing higher than the section protecting the community. Residents behind the higher section suffered far less damage from the flash flood.\n\n"
              + "The DPWH has since built a 109-meter gabion wall dike, three meters high. Crews also carried out dredging to protect the community from future flash floods.",
                0,
                "pictures/news-covers/dizon-ongoing-flood-control-probe-never-targeting-davao-city.jpg"));

        // Story 3
        ALL.add(new NewsItem(3,
                "VP Sara legal team requests copy of Gracioso's affidavit",
                "Politics",
                "David Ezra M. Francisquete",
                "SunStar Davao",
                "Oct 4, 2026, 8:21 AM",
                "Vice President Sara Duterte asked the National Bureau of Investigation (NBI) for a copy of the affidavit and supporting documents of dismissed police officer Rodulfo M. Gracioso Jr. She wants the documents before she responds to claims he delivered cash to her and other members of the Duterte family.\n\n"
              + "Her legal team made the request after the NBI invited her to a conference on the claims. In an October 1 letter to NBI Director Melvin A. Matibag, the law firm Chua Lim & Associates said the NBI's September 30 letter mentioned an attached copy of the sworn statement, but no copy came with it. The lawyers said Duterte could not give a meaningful reply without the document.\n\n"
              + "The lawyers asked for a complete and clear copy of the sworn statement, all attachments, and any supporting evidence Gracioso submitted. They said the papers would let her assess the claims and prepare a response.\n\n"
              + "The NBI set the conference for October 5 at 10 a.m. The lawyers asked to move it to October 8 at 10 a.m., saying neither the Vice President nor her counsel could attend on the original date. The new date assumes they receive the documents in time. On October 3, her counsel, Atty. Paul Lawrence Lim, confirmed she received the invitation without an official copy of the affidavit. He said she will act once it arrives.\n\n"
              + "Gracioso is a former police officer who served in the security detail of former House Speaker Lord Allan Velasco. He claims he delivered suitcases of cash to Sara Duterte, former President Rodrigo Duterte, and Davao City 1st District Rep. Paolo Duterte on Velasco's instructions. The people named deny the claims.\n\n"
              + "The NBI is still validating the claims and evidence. Gracioso took a second polygraph test on September 30. The NBI said the result showed no deception on the statements tested. The bureau stressed the result does not prove the cash deliveries and other evidence needs verification.\n\n"
              + "Former Duterte aide Jefry Tupas, also named in the account, filed a sworn statement with the NBI denying the claims. He disputed several details, including alleged cash deliveries in 2019 and 2020. The Department of Justice is also reviewing the affidavit. It said it will weigh the full circumstances, including Gracioso's credibility and possible motives. The NBI investigation continues.",
                0,
                "pictures/news-covers/vp-sara-legal-team-requests-copy-of-graciosos-affidavit.jpg"));

        // Story 4
        ALL.add(new NewsItem(4,
                "Gatchalian upbeat on Sara Duterte impeachment trial verdict by November",
                "Nation",
                "Tina G. Santos",
                "INQUIRER.net",
                "Oct 4, 2026, 3:07 PM",
                "Senate President Sherwin Gatchalian said the impeachment court aims to reach a verdict on Vice President Sara Duterte's case by November. He spoke in a Sunday interview with radio station dzBB. He put the timing between mid and late November and added a hopeful note. Asked whether the trial would end and a verdict follow by then, he said he thinks so.\n\n"
              + "Earlier, he said the Senate expects to finish the proceedings before Christmas. He now sees a faster pace because of recent changes. Within this week or the next, the prosecution should finish presenting evidence on Article 2, the unexplained wealth charge. The trial then moves to Article 4, the bribery charge. After that, the defense takes its turn.\n\n"
              + "Gatchalian expects the defense phase to run more smoothly because everyone has learned the process. He estimated 30 to 45 days for it. He called the figure a personal estimate and admitted he could be wrong, since the hearing schedule shifts as events unfold.\n\n"
              + "The Senate also has to balance the trial with its regular lawmaking. Last week, the defense asked to defer the prosecution's presentation of a witness from the Anti-Money Laundering Council to Monday. All proceedings paused until then. Gatchalian said the schedule depends on the witnesses. Some witnesses were removed from the confidential funds article and the number of witnesses on unexplained wealth was reduced.\n\n"
              + "He repeated his wish to see the verdict before Christmas. Court spokesperson Reginald Tongol said earlier the court expects a verdict by December 16. Sen. Francis Pangilinan disagreed with this statement and said no talks on such a timeline took place.",
                0,
                "pictures/news-covers/gatchalian-upbeat-on-sara-duterte-impeachment-trial-verdict-by-november.jpeg"));

        // Story 5
        ALL.add(new NewsItem(5,
                "DOE awaits battery storage for 3 months amid Visayas outages",
                "Business",
                "Daniza Fernandez",
                "ABS-CBN News",
                "Oct 3, 2026, 9:59 PM PHT",
                "The Department of Energy (DOE) has waited three months for battery energy storage systems. The systems are expected to help address the power outages in the Visayas.\n\n"
              + "Energy officials are coordinating with the National Grid Corporation of the Philippines (NGCP) and power generation companies to ensure grid stability and prevent further disruptions in the Visayas region.",
                0,
                "pictures/news-covers/doe-awaits-battery-storage-for-3-months-amid-visayas-outages-2159.jpg"));

        // Story 6
        ALL.add(new NewsItem(6,
                "Unhealthy air quality recorded in several Metro Manila areas, DENR-EMB",
                "Environment",
                "Vince Angelo Ferreras",
                "GMA News",
                "Oct 4, 2026, 1:30 PM",
                "Several areas in Metro Manila recorded elevated levels of fine particulate matter (PM 2.5) on Sunday morning. The Department of Environment and Natural Resources, through its Environmental Management Bureau (DENR-EMB), said readings reached levels unhealthy for sensitive groups.\n\n"
              + "The agency tied the haze to smoke and transboundary haze from ongoing fires in Kalimantan, Indonesia. Prevailing winds likely carried the smoke toward the Philippines.\n\n"
              + "As of 8 a.m., nine monitoring stations showed unhealthy air. They covered Valenzuela, Quezon City (Ateneo), Marikina (Parang), San Juan City, Mandaluyong, Taguig (TUP), Pasay, Parañaque (PEATC), and Las Piñas. Air quality stayed fair in Navotas, Pateros, Parañaque (Don Bosco), Muntinlupa (Filinvest City), and Muntinlupa (Bilibid).\n\n"
              + "The fires in Kalimantan began in August. Air quality in Metro Manila started to improve in early September after the wind direction shifted. The DENR-EMB had earlier reported better readings in several areas.\n\n"
              + "The agency urged the public to limit long outdoor activity, especially in areas with visible haze. People sensitive to air pollution should limit exposure and take precautions. This group includes children, older persons, and people with respiratory or heart conditions. The agency also advised wearing face masks, particularly N95 masks, in haze-affected areas.",
                0,
                "pictures/news-covers/unhealthy-air-quality-recorded-in-several-metro-manila-areas-denr-emb.jpg"));

        // Story 7
        ALL.add(new NewsItem(7,
                "Jeus Gabriel Yape, flag bearer ng Pilipinas sa closing ceremony ng Asian Games",
                "Sports",
                "Bombo Ivan Rizada",
                "Bombo Radyo News",
                "Oct 3, 2026, 9:06 PM",
                "Taekwondo gold medalist Jeus Gabriel Derrick Yape will carry the Philippine flag at the closing ceremony of the 20th Asian Games Aichi Nagoya 2026 on Sunday.\n\n"
              + "Philippine Olympic Committee President Abraham Tolentino announced the appointment on Saturday. Tolentino said the 22-year-old athlete earned the honor with his gold medal in the mixed individual virtual taekwondo event. Yape also won bronze in the men's individual poomsae.\n\n"
              + "The report calls the Philippine taekwondo campaign historic. It says the team won one gold, three silver, and one bronze medal.\n\n"
              + "Yape will march with silver medalists Juliana Mykahil Candelaria, Tachiana Keizha Mangin, Kurt Bryan Barbosa, and Carlo Paalam in the parade of athletes. The closing ceremony takes place at Mizuho Park Athletics Stadium in Nagoya City at 5:00 p.m.",
                0,
                "pictures/news-covers/jeus-gabriel-yape-flag-bearer-ng-pilipinas-sa-closing-ceremony-ng-asian-games.webp"));

        // Story 8
        ALL.add(new NewsItem(8,
                "SpaceX flight naging matagumpay",
                "Sci-Tech",
                "Bombo Jovino Galang",
                "Bombo Radyo News",
                "Sep 29, 2026, 3:09 AM",
                "SpaceX completed a successful Starship flight. The company launched the vehicle from Starbase in Texas. The report describes it as the most powerful rocket ever built.\n\n"
              + "The rocket reached orbit and placed 26 operational Starlink V3 satellites there. After several hours in orbit, the vehicle came down in a part of the Pacific Ocean. The stay in space was shorter than the planned 10 hours.\n\n"
              + "NASA Administrator Jared Isaacman congratulated SpaceX on the result. The report adds that SpaceX is expected to attempt a moon landing next year.",
                0,
                "pictures/news-covers/spacex-flight-naging-matagumpay.webp"));

        // Story 9
        ALL.add(new NewsItem(9,
                "Young eagle rescued in Baguio village",
                "Environment",
                "Artemio Dumlao",
                "Philstar.com",
                "Oct 4, 2026, 4:29 PM",
                "A young eagle was rescued in Barangay Loakan Proper, Baguio City, on Friday, October 2. Authorities took the bird for assessment and rehabilitation.\n\n"
              + "Leticia Amoguis said her husband, Ed, found the bird around 10 a.m. in the garden of a house the family rents in Purok Bubon. The family recognized the bird as protected wildlife and sought help right away.\n\n"
              + "They first called Baguio 911. On advice from the hotline, they contacted Baguio City Police Station 4. Officers went to the home of William Guidangen and took custody of the bird.\n\n"
              + "Authorities later turned the eagle over for assessment and proper care. They are working toward its eventual rehabilitation.\n\n"
              + "Mayor Benjamin Magalong commended the Amoguis family, Baguio 911, and the Baguio City Police Office for their quick response and for keeping the bird safe.\n\n"
              + "Authorities reminded the public not to handle, keep, or care for wild animals alone. People who find injured, stranded, or displaced wildlife should report it to the proper authorities so the animals receive the right help.",
                0,
                "pictures/news-covers/young-eagle-rescued-baguio-village.jpg"));

        // Story 10
        ALL.add(new NewsItem(10,
                "SB19 sings ASEAN 2026 official song",
                "Entertainment",
                "ABS-CBN News",
                "ABS-CBN Entertainment",
                "Oct 4, 2026, 12:07 PM PHT",
                "The Department of Tourism has unveiled the official song of the Association of Southeast Asian Nations (ASEAN) 2026. P-pop group SB19, called the Kings of P-Pop in the report, performs the song.",
                0,
                "pictures/news-covers/sb19_asean_song.jpg"));

        // Story 11
        ALL.add(new NewsItem(11,
                "Gov't lifts temporary ban on Discord after online safety commitment",
                "Technology",
                "Jan Escosio",
                "INQUIRER.net",
                "Sep 24, 2026, 6:58 PM",
                "The Department of Information and Communications Technology (DICT) and the Cybercrime Investigation and Coordinating Center (CICC) lifted the temporary ban on Discord. The messaging platform committed to stronger child safety protocols and counter-extremism measures.\n\n"
              + "The decision followed a meeting between Philippine officials and senior Discord executives. The group included the platform's Asia-Pacific public policy directors.\n\n"
              + "During the talks, Discord pledged to address government concerns on nihilistic violent extremism, grooming, the radicalization of minors, and threats of violence in schools and communities. The platform also agreed to strengthen its child-protection tools and speed up coordination with local authorities.\n\n"
              + "DICT Secretary Henry R. Aguda said the government stepped in to hold digital platforms accountable for user safety. He said the country respects freedom of expression but rejected the idea of using it as cover for predators and groomers. Any company operating in the Philippines, he said, carries responsibility for Filipino children, and distance gives no immunity.\n\n"
              + "The two agencies explained the ban served to prompt concrete action from the company. Both will keep watching Discord's compliance, along with other digital platforms, to protect users from online threats.\n\n"
              + "The CICC will release specific details on Discord's safety protocols and local reporting channels.",
                0,
                "pictures/news-covers/discord_ban_lifted.jpg"));

        // Story 12
        ALL.add(new NewsItem(12,
                "RDC-7 seeks power emergency declaration amid CV brownouts",
                "Energy",
                "Airam Limatog",
                "Cebu Daily News",
                "Oct 4, 2026, 1:36 PM",
                "The Regional Development Council (RDC) is asking for a State of Power Emergency in Central Visayas. The region still faces tight electricity supply and recurring rotational brownouts. The council wants the Office of the President to issue the declaration on the recommendation of the Department of Energy.\n\n"
              + "The council says the declaration would let authorities act faster on immediate measures to ease the shortage. It would also speed up projects to add or improve supply, including new and expanded power plants and priority transmission and substation projects of the National Grid Corporation of the Philippines (NGCP).\n\n"
              + "RDC-7 made the appeal at its third quarter full council meeting on September 30. Cebu Gov. Pamela Baricuatro chaired the meeting, according to the Provincial Information Office.\n\n"
              + "Cebu is also preparing backup measures. The provincial government offers solar panels for barangay centers through its menu of services. Barangay officials choose whether to avail.\n\n"
              + "The Cebu Provincial Board earlier asked power distributors and electric cooperatives to prepare steps to ease the impact on consumers. Board Members Antonio Bacaltos Jr. and Lakambini Reluya sponsored the resolution, approved on September 14, 2026. The measure seeks fewer rotational brownouts and shorter outages. It also asks utilities to give priority to hospitals, water pumping stations, and emergency services, to identify other power sources for shortages, and to improve public advisories. Utilities and cooperatives must submit contingency plans to the Office of the Governor before the Cebu Energy Summit on October 7, 2026. The summit brings together officials, energy companies, business groups, and investors.\n\n"
              + "The Visayas grid logged several yellow and red alerts in recent months. Some generating units went offline and the Mindanao Grid sent limited power. Plants run by Therma Visayas Inc. and Panay Energy Development Corporation were among the affected facilities.\n\n"
              + "At a September 30 news forum, NGCP engineer Amado Otarra III said all baseload plants in the Visayas had returned to operation. One 150-megawatt plant in Panay remained offline and was expected back by November 9.\n\n"
              + "The supply buffer stays thin. For Sunday, October 4, the Visayas had 2,607 megawatts of available capacity against a projected peak demand of 2,361 megawatts. This left an operating margin of 246 megawatts, based on information as of 10 a.m. on October 2.",
                0,
                "pictures/news-covers/rdc7_power_emergency.jpg"));

        // Story 13
        ALL.add(new NewsItem(13,
                "TECNO unveils CAMON SLIM 5G in fashion-inspired launch",
                "Technology",
                "DT",
                "Daily Tribune",
                "Oct 2, 2026, 6:21 PM",
                "TECNO Philippines unveiled the CAMON SLIM 5G at a fashion-inspired launch. The photo shows a group of models at a runway-style presentation. A separate Daily Tribune listing describes the phone as a smartphone with a 6.39-millimeter body, a 6,000mAh battery, and a 50-megapixel camera.",
                0,
                "pictures/news-covers/tecno_camon_slim.jpg"));

        // Story 14
        ALL.add(new NewsItem(14,
                "Rising fuel prices cut into Davao drivers' earnings",
                "Economy",
                "Ian Peter C. Guanzon",
                "Davao Today",
                "Oct 4, 2026",
                "For Davao City jeepney driver Gomer Sanchez, a long day behind the wheel now leaves little money to take home. Diesel prices crossed the three-digit mark.\n\n"
              + "Sanchez, 41, has driven his route for more than four years. Before that, he drove his own tricycle along Ramon Magsaysay Avenue. Competition from unregistered vehicles and electric tricycles, along with franchise costs, pushed him to switch to a four-wheeler.\n\n"
              + "Fuel now takes a bigger share of his pay. He spends 300 pesos on fuel for three runs. The same runs cost 150 pesos before. On busy days he earns 800 to 900 pesos, but fuel and vehicle rental leave far less. On one slow day he took home only 400 pesos. He supports his wife and two children, one in Grade 12 and one in Grade 3, as the only earner in the household.\n\n"
              + "The government recently raised the minimum jeepney fare by one peso to offset regular fuel price hikes. Sanchez says the increase helps a little, but he worries about commuters, most of whom are students and minimum-wage workers.\n\n"
              + "Driver Joshua Reusora, 30, spends more than 300 pesos on fuel after about eight rounds a day. He keeps around 500 pesos, which he calls too little for a driver with a family. He says a fare of 15 pesos would give drivers more room. Driver Edward Intong, 43, prefers a different fix. He wants the government to lower fuel prices instead of raising fares. He adds that higher water and electricity bills eat into what drivers earn.\n\n"
              + "The drivers' concerns match demands raised on September 30 along Roxas Avenue, where progressive groups joined the nationwide strike called by Piston. Protesters demanded lower fuel prices, removal of VAT on fuel, and repeal of the Oil Deregulation Law. Abdul Rauf Sissay of Bayan in Southern Mindanao said consultations with drivers and operators showed fuel costs and basic goods as top worries. He said the one-peso increase falls short. He also called for higher wages, citing the 540-peso regional minimum wage as too low for a family of five or six, and asked what help drivers displaced by the Davao Bus Project would receive.\n\n"
              + "Free government rides affect routes unevenly. Sanchez says his short route sees little effect. Drivers on longer routes such as Buhangin, Mintal, and Toril feel the pull of free buses, which offer air conditioning and Wi-Fi.\n\n"
              + "Sanchez does not oppose the public transport modernization program. He says the timing is early, since drivers need alternative livelihoods first.\n\n"
              + "Kat Dalon of the Sabokahan Unity of Lumad Women says high fuel prices also hurt communities outside the city. Higher transport costs raise the price of goods and make it harder for farmers and Indigenous communities to bring products to market.",
                0,
                "pictures/news-covers/davao_fuel_drivers.png"));

        // Story 15
        ALL.add(new NewsItem(15,
                "Officials: Davao water supply sufficient for early El Niño",
                "Environment",
                "Sun Star Davao Digital",
                "SunStar Davao",
                "Oct 4, 2026, 9:01 AM",
                "Davao City has enough water to get through the early months of the expected very strong El Niño, called the Mega El Niño, according to officials. They still urge residents to store water, conserve it, and protect water sources before conditions worsen.\n\n"
              + "Councilor Temujin Ocampo chairs the City Council committee on environment and natural resources. He said monthly monitoring with the Davao City Water District (DCWD) and bulk supplier Apo Agua shows no critical supply drops. He spoke at the Isyu Karon media forum on October 2. Apo Agua noted a small drop in river levels in the Panigan-Tamugan system, but performance stays strong across the main distribution network. Current reserves, he said, hold through the first quarter of next year.\n\n"
              + "Committee records show Davao City used an average of 376 million liters per day in 2025. Apo Agua holds approval for 681 million liters per day and delivers roughly 340 million now. This surface water buffer lets DCWD pull less from its deep wells, which gives groundwater time to recharge. DCWD spokesperson Jovana Cresta Duhaylungsod said the wells yield up to 350 million liters per day from depths of 200 to 250 meters and serve as a second line of defense. Combined output meets the city's daily need of 350 to 400 million liters. Ocampo cautioned against proposals to export local water to nearby local governments during the dry spell and said the city should come first.\n\n"
              + "The Department of Agriculture in Davao Region is preparing 921 million pesos for El Niño response. At a September 16 forum, Joedel Leliza of its disaster risk reduction office listed a 729-million-peso action plan now running, 66.3 million pesos in ongoing procurement, and a 126-million-peso request to the national government. Another 40 million pesos goes to preparation, and 9.9 million pesos goes to saving production in vulnerable areas. Farmers on high-risk land receive support to switch to drought-tolerant crops such as watermelon and soybeans. The plan also covers veterinary drugs, biologics, and feed to protect livestock and poultry from heat stress.\n\n"
              + "The Department of Trade and Industry said on October 1 that national bottled water supply remains adequate. It discouraged hoarding, stepped up price monitoring, and warned sellers against overpricing drums, containers, and other essentials. Violators face fines and legal penalties.\n\n"
              + "Ocampo urged the public to stop tree cutting and illegal land conversion in the Panigan-Tamugan watershed. City health officials warned of higher contamination risks during long dry spells. Marc Dennis Serrano of the City Health Office said urban systems stay secure, but remote areas such as Marilog District, which depend on unmonitored springs, face drying and possible fecal contamination. He urged rural residents to boil all untreated drinking water. The office is also speeding up its Zero Open Defecation campaign. Davao City holds Grade 1 status, and reaching Grade 2 stays hard in informal coastal settlements.\n\n"
              + "DCWD advises households to install 500 to 1,000-liter tanks to collect water during off-peak hours. National agencies have begun deploying mobile solar pumps and building rainwater-harvesting structures in high-risk farming areas.\n\n"
              + "Agricultural drought forecasts show below-normal rainfall from November to January and far below normal by February 2027. Pagasa warned on September 23 the El Niño will grow into a very strong event between September and December and last into mid-2027.",
                0,
                "pictures/news-covers/davao_water_el_nino.jpg"));
    }

    public static List<NewsItem> getAll() {
        return ALL;
    }

    public static NewsItem getById(int id) {
        for (NewsItem item : ALL) {
            if (item.id == id) return item;
        }
        return null;
    }

    public static List<String> getComments(int newsId) {
        List<String> list = COMMENTS.get(newsId);
        if (list == null) {
            list = new ArrayList<>();
            COMMENTS.put(newsId, list);
        }
        return list;
    }

    public static void addComment(int newsId, String text) {
        getComments(newsId).add(text);
    }
}
