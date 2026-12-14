package com.example.dreampro.models

object SquadBuilder {

    private data class RawPlayer(
        val name: String,
        val role: String,
        val points: Double,
        val credits: Double,
        val sel: String
    )

    private val squads: Map<String, List<RawPlayer>> = mapOf(
        "IND" to listOf(
            RawPlayer("Rishabh Pant", "WK", 58.0, 9.0, "86%"),
            RawPlayer("KL Rahul", "WK", 52.0, 8.5, "74%"),
            RawPlayer("Sanju Samson", "WK", 46.0, 8.5, "63%"),
            RawPlayer("Virat Kohli", "BAT", 74.0, 10.0, "94%"),
            RawPlayer("Rohit Sharma", "BAT", 68.0, 9.5, "91%"),
            RawPlayer("Suryakumar Yadav", "BAT", 64.0, 9.5, "88%"),
            RawPlayer("Shubman Gill", "BAT", 60.0, 9.0, "82%"),
            RawPlayer("Yashasvi Jaiswal", "BAT", 56.0, 9.0, "79%"),
            RawPlayer("Hardik Pandya", "AR", 66.0, 9.5, "90%"),
            RawPlayer("Ravindra Jadeja", "AR", 58.0, 9.0, "81%"),
            RawPlayer("Axar Patel", "AR", 50.0, 8.5, "70%"),
            RawPlayer("Jasprit Bumrah", "BOW", 76.0, 10.0, "95%"),
            RawPlayer("Mohammed Shami", "BOW", 62.0, 9.0, "83%"),
            RawPlayer("Kuldeep Yadav", "BOW", 56.0, 8.5, "76%"),
            RawPlayer("Arshdeep Singh", "BOW", 54.0, 8.5, "72%")
        ),
        "AUS" to listOf(
            RawPlayer("Josh Inglis", "WK", 50.0, 8.5, "76%"),
            RawPlayer("Alex Carey", "WK", 44.0, 8.0, "58%"),
            RawPlayer("Travis Head", "BAT", 72.0, 10.0, "93%"),
            RawPlayer("Steve Smith", "BAT", 62.0, 9.5, "85%"),
            RawPlayer("Marnus Labuschagne", "BAT", 52.0, 8.5, "69%"),
            RawPlayer("Jake Fraser-McGurk", "BAT", 50.0, 8.5, "66%"),
            RawPlayer("Glenn Maxwell", "AR", 66.0, 9.5, "89%"),
            RawPlayer("Mitchell Marsh", "AR", 60.0, 9.0, "84%"),
            RawPlayer("Marcus Stoinis", "AR", 54.0, 8.5, "75%"),
            RawPlayer("Cameron Green", "AR", 48.0, 8.5, "64%"),
            RawPlayer("Pat Cummins", "BOW", 68.0, 9.5, "90%"),
            RawPlayer("Mitchell Starc", "BOW", 66.0, 9.5, "88%"),
            RawPlayer("Adam Zampa", "BOW", 60.0, 9.0, "82%"),
            RawPlayer("Josh Hazlewood", "BOW", 58.0, 9.0, "78%"),
            RawPlayer("Nathan Lyon", "BOW", 54.0, 8.5, "71%")
        ),
        "ENG" to listOf(
            RawPlayer("Jos Buttler", "WK", 68.0, 9.5, "91%"),
            RawPlayer("Phil Salt", "WK", 58.0, 9.0, "82%"),
            RawPlayer("Joe Root", "BAT", 66.0, 9.5, "88%"),
            RawPlayer("Harry Brook", "BAT", 60.0, 9.0, "81%"),
            RawPlayer("Ben Duckett", "BAT", 52.0, 8.5, "70%"),
            RawPlayer("Ben Stokes", "AR", 66.0, 9.5, "87%"),
            RawPlayer("Liam Livingstone", "AR", 56.0, 8.5, "76%"),
            RawPlayer("Will Jacks", "AR", 52.0, 8.5, "71%"),
            RawPlayer("Sam Curran", "AR", 54.0, 8.5, "73%"),
            RawPlayer("Jofra Archer", "BOW", 64.0, 9.0, "85%"),
            RawPlayer("Adil Rashid", "BOW", 60.0, 9.0, "80%"),
            RawPlayer("Mark Wood", "BOW", 58.0, 8.5, "77%")
        ),
        "PAK" to listOf(
            RawPlayer("Mohammad Rizwan", "WK", 66.0, 9.5, "90%"),
            RawPlayer("Usman Khan", "WK", 42.0, 8.0, "51%"),
            RawPlayer("Babar Azam", "BAT", 70.0, 10.0, "93%"),
            RawPlayer("Fakhar Zaman", "BAT", 58.0, 9.0, "81%"),
            RawPlayer("Saim Ayub", "BAT", 54.0, 8.5, "74%"),
            RawPlayer("Saud Shakeel", "BAT", 50.0, 8.5, "66%"),
            RawPlayer("Shadab Khan", "AR", 58.0, 9.0, "80%"),
            RawPlayer("Salman Ali Agha", "AR", 52.0, 8.5, "71%"),
            RawPlayer("Shaheen Afridi", "BOW", 68.0, 9.5, "91%"),
            RawPlayer("Naseem Shah", "BOW", 60.0, 9.0, "83%"),
            RawPlayer("Haris Rauf", "BOW", 58.0, 8.5, "79%"),
            RawPlayer("Abrar Ahmed", "BOW", 50.0, 8.5, "65%")
        ),
        "SA" to listOf(
            RawPlayer("Heinrich Klaasen", "WK", 68.0, 9.5, "91%"),
            RawPlayer("Quinton de Kock", "WK", 64.0, 9.5, "88%"),
            RawPlayer("Aiden Markram", "BAT", 60.0, 9.0, "83%"),
            RawPlayer("David Miller", "BAT", 58.0, 9.0, "80%"),
            RawPlayer("Tristan Stubbs", "BAT", 54.0, 8.5, "75%"),
            RawPlayer("Marco Jansen", "AR", 64.0, 9.0, "86%"),
            RawPlayer("Wiaan Mulder", "AR", 48.0, 8.0, "59%"),
            RawPlayer("Kagiso Rabada", "BOW", 66.0, 9.5, "89%"),
            RawPlayer("Anrich Nortje", "BOW", 60.0, 9.0, "82%"),
            RawPlayer("Keshav Maharaj", "BOW", 56.0, 8.5, "76%"),
            RawPlayer("Gerald Coetzee", "BOW", 54.0, 8.5, "73%")
        ),
        "NZ" to listOf(
            RawPlayer("Devon Conway", "WK", 60.0, 9.0, "84%"),
            RawPlayer("Tom Latham", "WK", 52.0, 8.5, "70%"),
            RawPlayer("Kane Williamson", "BAT", 68.0, 9.5, "91%"),
            RawPlayer("Daryl Mitchell", "BAT", 62.0, 9.0, "85%"),
            RawPlayer("Glenn Phillips", "BAT", 58.0, 9.0, "80%"),
            RawPlayer("Rachin Ravindra", "AR", 66.0, 9.5, "89%"),
            RawPlayer("Mitchell Santner", "AR", 58.0, 8.5, "79%"),
            RawPlayer("Trent Boult", "BOW", 66.0, 9.5, "88%"),
            RawPlayer("Matt Henry", "BOW", 60.0, 9.0, "81%"),
            RawPlayer("Lockie Ferguson", "BOW", 56.0, 8.5, "75%"),
            RawPlayer("Tim Southee", "BOW", 52.0, 8.5, "70%")
        ),
        "SL" to listOf(
            RawPlayer("Kusal Mendis", "WK", 60.0, 9.0, "84%"),
            RawPlayer("Pathum Nissanka", "BAT", 64.0, 9.0, "87%"),
            RawPlayer("Charith Asalanka", "BAT", 58.0, 9.0, "80%"),
            RawPlayer("Kamindu Mendis", "BAT", 60.0, 9.0, "82%"),
            RawPlayer("Wanindu Hasaranga", "AR", 68.0, 9.5, "91%"),
            RawPlayer("Angelo Mathews", "AR", 52.0, 8.5, "70%"),
            RawPlayer("Dunith Wellalage", "AR", 54.0, 8.5, "74%"),
            RawPlayer("Maheesh Theekshana", "BOW", 60.0, 9.0, "82%"),
            RawPlayer("Matheesha Pathirana", "BOW", 62.0, 9.0, "85%"),
            RawPlayer("Asitha Fernando", "BOW", 52.0, 8.5, "69%"),
            RawPlayer("Dilshan Madushanka", "BOW", 50.0, 8.0, "65%")
        ),
        "BAN" to listOf(
            RawPlayer("Litton Das", "WK", 56.0, 9.0, "80%"),
            RawPlayer("Mushfiqur Rahim", "WK", 54.0, 8.5, "76%"),
            RawPlayer("Najmul Hossain Shanto", "BAT", 58.0, 9.0, "82%"),
            RawPlayer("Towhid Hridoy", "BAT", 54.0, 8.5, "75%"),
            RawPlayer("Shakib Al Hasan", "AR", 68.0, 9.5, "91%"),
            RawPlayer("Mehidy Hasan Miraz", "AR", 62.0, 9.0, "85%"),
            RawPlayer("Rishad Hossain", "AR", 54.0, 8.5, "74%"),
            RawPlayer("Mustafizur Rahman", "BOW", 62.0, 9.0, "84%"),
            RawPlayer("Taskin Ahmed", "BOW", 60.0, 9.0, "81%"),
            RawPlayer("Nahid Rana", "BOW", 54.0, 8.5, "73%"),
            RawPlayer("Shoriful Islam", "BOW", 52.0, 8.5, "70%")
        ),
        "AFG" to listOf(
            RawPlayer("Rahmanullah Gurbaz", "WK", 66.0, 9.5, "90%"),
            RawPlayer("Ibrahim Zadran", "BAT", 62.0, 9.0, "85%"),
            RawPlayer("Hashmatullah Shahidi", "BAT", 50.0, 8.5, "67%"),
            RawPlayer("Rahmat Shah", "BAT", 52.0, 8.5, "70%"),
            RawPlayer("Rashid Khan", "AR", 74.0, 10.0, "95%"),
            RawPlayer("Mohammad Nabi", "AR", 60.0, 9.0, "83%"),
            RawPlayer("Azmatullah Omarzai", "AR", 62.0, 9.0, "84%"),
            RawPlayer("Fazalhaq Farooqi", "BOW", 64.0, 9.0, "86%"),
            RawPlayer("Naveen-ul-Haq", "BOW", 58.0, 8.5, "79%"),
            RawPlayer("Noor Ahmad", "BOW", 56.0, 8.5, "76%"),
            RawPlayer("Allah Ghazanfar", "BOW", 54.0, 8.5, "72%")
        ),
        "WI" to listOf(
            RawPlayer("Nicholas Pooran", "WK", 70.0, 9.5, "92%"),
            RawPlayer("Shai Hope", "WK", 58.0, 9.0, "80%"),
            RawPlayer("Rovman Powell", "BAT", 56.0, 9.0, "78%"),
            RawPlayer("Brandon King", "BAT", 54.0, 8.5, "74%"),
            RawPlayer("Sherfane Rutherford", "BAT", 52.0, 8.5, "71%"),
            RawPlayer("Andre Russell", "AR", 68.0, 9.5, "90%"),
            RawPlayer("Jason Holder", "AR", 58.0, 9.0, "81%"),
            RawPlayer("Romario Shepherd", "AR", 54.0, 8.5, "75%"),
            RawPlayer("Alzarri Joseph", "BOW", 60.0, 9.0, "83%"),
            RawPlayer("Akeal Hosein", "BOW", 58.0, 8.5, "79%"),
            RawPlayer("Gudakesh Motie", "BOW", 56.0, 8.5, "76%")
        ),
        "IRE" to listOf(
            RawPlayer("Lorcan Tucker", "WK", 54.0, 8.5, "76%"),
            RawPlayer("Paul Stirling", "BAT", 62.0, 9.0, "86%"),
            RawPlayer("Andrew Balbirnie", "BAT", 56.0, 9.0, "79%"),
            RawPlayer("Harry Tector", "BAT", 60.0, 9.0, "84%"),
            RawPlayer("Curtis Campher", "AR", 64.0, 9.5, "88%"),
            RawPlayer("Mark Adair", "AR", 62.0, 9.0, "85%"),
            RawPlayer("George Dockrell", "AR", 54.0, 8.5, "74%"),
            RawPlayer("Josh Little", "BOW", 60.0, 9.0, "83%"),
            RawPlayer("Craig Young", "BOW", 52.0, 8.5, "71%"),
            RawPlayer("Barry McCarthy", "BOW", 54.0, 8.5, "73%"),
            RawPlayer("Ben White", "BOW", 46.0, 8.0, "59%")
        ),
        "ZIM" to listOf(
            RawPlayer("Clive Madande", "WK", 46.0, 8.0, "63%"),
            RawPlayer("Craig Ervine", "BAT", 56.0, 9.0, "79%"),
            RawPlayer("Brian Bennett", "BAT", 54.0, 8.5, "75%"),
            RawPlayer("Dion Myers", "BAT", 48.0, 8.0, "64%"),
            RawPlayer("Sikandar Raza", "AR", 72.0, 10.0, "94%"),
            RawPlayer("Sean Williams", "AR", 64.0, 9.5, "87%"),
            RawPlayer("Ryan Burl", "AR", 54.0, 8.5, "74%"),
            RawPlayer("Blessing Muzarabani", "BOW", 62.0, 9.0, "85%"),
            RawPlayer("Richard Ngarava", "BOW", 60.0, 9.0, "82%"),
            RawPlayer("Tendai Chatara", "BOW", 50.0, 8.5, "67%"),
            RawPlayer("Wellington Masakadza", "BOW", 48.0, 8.0, "64%")
        ),
        "NED" to listOf(
            RawPlayer("Scott Edwards", "WK", 60.0, 9.0, "84%"),
            RawPlayer("Max O'Dowd", "BAT", 58.0, 9.0, "81%"),
            RawPlayer("Vikramjit Singh", "BAT", 52.0, 8.5, "72%"),
            RawPlayer("Sybrand Engelbrecht", "BAT", 54.0, 8.5, "75%"),
            RawPlayer("Bas de Leede", "AR", 68.0, 9.5, "91%"),
            RawPlayer("Logan van Beek", "AR", 62.0, 9.0, "85%"),
            RawPlayer("Colin Ackermann", "AR", 56.0, 8.5, "77%"),
            RawPlayer("Paul van Meekeren", "BOW", 60.0, 9.0, "83%"),
            RawPlayer("Aryan Dutt", "BOW", 56.0, 8.5, "76%"),
            RawPlayer("Vivian Kingma", "BOW", 50.0, 8.0, "66%"),
            RawPlayer("Tim Pringle", "BOW", 48.0, 8.0, "62%")
        ),
        "SCO" to listOf(
            RawPlayer("Matthew Cross", "WK", 52.0, 8.5, "73%"),
            RawPlayer("Richie Berrington", "BAT", 62.0, 9.0, "85%"),
            RawPlayer("George Munsey", "BAT", 60.0, 9.0, "83%"),
            RawPlayer("Michael Jones", "BAT", 50.0, 8.5, "68%"),
            RawPlayer("Brandon McMullen", "AR", 66.0, 9.5, "89%"),
            RawPlayer("Michael Leask", "AR", 58.0, 8.5, "79%"),
            RawPlayer("Chris Greaves", "AR", 50.0, 8.5, "67%"),
            RawPlayer("Mark Watt", "BOW", 62.0, 9.0, "84%"),
            RawPlayer("Safyaan Sharif", "BOW", 56.0, 8.5, "76%"),
            RawPlayer("Brad Wheal", "BOW", 54.0, 8.5, "72%"),
            RawPlayer("Chris Sole", "BOW", 50.0, 8.0, "65%")
        ),
        "NEP" to listOf(
            RawPlayer("Aasif Sheikh", "WK", 56.0, 9.0, "80%"),
            RawPlayer("Anil Sah", "WK", 48.0, 8.0, "64%"),
            RawPlayer("Rohit Paudel", "BAT", 62.0, 9.0, "86%"),
            RawPlayer("Kushal Bhurtel", "BAT", 58.0, 9.0, "82%"),
            RawPlayer("Dipendra Singh Airee", "AR", 70.0, 9.5, "93%"),
            RawPlayer("Kushal Malla", "AR", 60.0, 9.0, "83%"),
            RawPlayer("Gulshan Jha", "AR", 54.0, 8.5, "74%"),
            RawPlayer("Karan KC", "AR", 58.0, 8.5, "79%"),
            RawPlayer("Sandeep Lamichhane", "BOW", 68.0, 9.5, "91%"),
            RawPlayer("Sompal Kami", "BOW", 58.0, 8.5, "78%"),
            RawPlayer("Lalit Rajbanshi", "BOW", 54.0, 8.5, "72%")
        ),
        "UAE" to listOf(
            RawPlayer("Vriitya Aravind", "WK", 56.0, 9.0, "80%"),
            RawPlayer("Muhammad Waseem", "BAT", 68.0, 9.5, "91%"),
            RawPlayer("Alishan Sharafu", "BAT", 54.0, 8.5, "74%"),
            RawPlayer("Asif Khan", "BAT", 52.0, 8.5, "70%"),
            RawPlayer("Rohan Mustafa", "AR", 58.0, 9.0, "79%"),
            RawPlayer("Basil Hameed", "AR", 54.0, 8.5, "73%"),
            RawPlayer("Aayan Afzal Khan", "AR", 60.0, 9.0, "82%"),
            RawPlayer("Junaid Siddique", "BOW", 60.0, 9.0, "83%"),
            RawPlayer("Zahoor Khan", "BOW", 56.0, 8.5, "76%"),
            RawPlayer("Karthik Meiyappan", "BOW", 54.0, 8.5, "72%"),
            RawPlayer("Muhammad Jawadullah", "BOW", 50.0, 8.0, "65%")
        ),
        "USA" to listOf(
            RawPlayer("Monank Patel", "WK", 60.0, 9.0, "84%"),
            RawPlayer("Andries Gous", "WK", 62.0, 9.0, "86%"),
            RawPlayer("Aaron Jones", "BAT", 60.0, 9.0, "83%"),
            RawPlayer("Nitish Kumar", "BAT", 52.0, 8.5, "71%"),
            RawPlayer("Corey Anderson", "AR", 60.0, 9.0, "82%"),
            RawPlayer("Harmeet Singh", "AR", 58.0, 8.5, "79%"),
            RawPlayer("Shadley van Schalkwyk", "AR", 52.0, 8.5, "70%"),
            RawPlayer("Saurabh Netravalkar", "BOW", 66.0, 9.5, "90%"),
            RawPlayer("Ali Khan", "BOW", 58.0, 8.5, "78%"),
            RawPlayer("Nosthush Kenjige", "BOW", 54.0, 8.5, "72%"),
            RawPlayer("Jasdeep Singh", "BOW", 50.0, 8.0, "65%")
        ),
        "NAM" to listOf(
            RawPlayer("Zane Green", "WK", 48.0, 8.0, "64%"),
            RawPlayer("Gerhard Erasmus", "BAT", 66.0, 9.5, "90%"),
            RawPlayer("Nikolaas Davin", "BAT", 54.0, 8.5, "74%"),
            RawPlayer("Michael van Lingen", "BAT", 52.0, 8.5, "70%"),
            RawPlayer("David Wiese", "AR", 64.0, 9.5, "87%"),
            RawPlayer("JJ Smit", "AR", 60.0, 9.0, "82%"),
            RawPlayer("Jan Frylinck", "AR", 58.0, 8.5, "79%"),
            RawPlayer("Ruben Trumpelmann", "BOW", 62.0, 9.0, "84%"),
            RawPlayer("Bernard Scholtz", "BOW", 58.0, 8.5, "78%"),
            RawPlayer("Tangeni Lungameni", "BOW", 50.0, 8.0, "66%"),
            RawPlayer("Ben Shikongo", "BOW", 48.0, 8.0, "61%")
        ),
        "OMN" to listOf(
            RawPlayer("Pratik Athavale", "WK", 48.0, 8.0, "63%"),
            RawPlayer("Aqib Ilyas", "BAT", 64.0, 9.5, "88%"),
            RawPlayer("Jatinder Singh", "BAT", 58.0, 9.0, "81%"),
            RawPlayer("Kashyap Prajapati", "BAT", 52.0, 8.5, "70%"),
            RawPlayer("Zeeshan Maqsood", "AR", 62.0, 9.0, "85%"),
            RawPlayer("Ayaan Khan", "AR", 56.0, 8.5, "76%"),
            RawPlayer("Mohammad Nadeem", "AR", 52.0, 8.5, "71%"),
            RawPlayer("Bilal Khan", "BOW", 62.0, 9.0, "84%"),
            RawPlayer("Kaleemullah", "BOW", 54.0, 8.5, "73%"),
            RawPlayer("Fayyaz Butt", "BOW", 52.0, 8.5, "69%"),
            RawPlayer("Shakeel Ahmed", "BOW", 48.0, 8.0, "62%")
        ),
        "CAN" to listOf(
            RawPlayer("Shreyas Movva", "WK", 50.0, 8.5, "68%"),
            RawPlayer("Aaron Johnson", "BAT", 60.0, 9.0, "83%"),
            RawPlayer("Navneet Dhaliwal", "BAT", 58.0, 9.0, "80%"),
            RawPlayer("Nicholas Kirton", "BAT", 56.0, 8.5, "77%"),
            RawPlayer("Saad Bin Zafar", "AR", 60.0, 9.0, "82%"),
            RawPlayer("Harsh Thaker", "AR", 56.0, 8.5, "75%"),
            RawPlayer("Dilpreet Bajwa", "AR", 50.0, 8.0, "65%"),
            RawPlayer("Kaleem Sana", "BOW", 62.0, 9.0, "85%"),
            RawPlayer("Dillon Heyliger", "BOW", 58.0, 8.5, "79%"),
            RawPlayer("Jeremy Gordon", "BOW", 54.0, 8.5, "73%"),
            RawPlayer("Junaid Siddiqui", "BOW", 48.0, 8.0, "63%")
        ),
        "IND-W" to listOf(
            RawPlayer("Richa Ghosh", "WK", 62.0, 9.0, "86%"),
            RawPlayer("Yastika Bhatia", "WK", 50.0, 8.5, "68%"),
            RawPlayer("Smriti Mandhana", "BAT", 74.0, 10.0, "95%"),
            RawPlayer("Harmanpreet Kaur", "BAT", 68.0, 9.5, "91%"),
            RawPlayer("Shafali Verma", "BAT", 62.0, 9.0, "84%"),
            RawPlayer("Jemimah Rodrigues", "BAT", 58.0, 9.0, "80%"),
            RawPlayer("Deepti Sharma", "AR", 72.0, 9.5, "93%"),
            RawPlayer("Pooja Vastrakar", "AR", 56.0, 8.5, "76%"),
            RawPlayer("Shreyanka Patil", "AR", 54.0, 8.5, "74%"),
            RawPlayer("Renuka Singh Thakur", "BOW", 64.0, 9.0, "87%"),
            RawPlayer("Radha Yadav", "BOW", 58.0, 8.5, "79%")
        ),
        "AUS-W" to listOf(
            RawPlayer("Alyssa Healy", "WK", 68.0, 9.5, "91%"),
            RawPlayer("Beth Mooney", "WK", 66.0, 9.5, "89%"),
            RawPlayer("Phoebe Litchfield", "BAT", 56.0, 8.5, "76%"),
            RawPlayer("Ellyse Perry", "AR", 76.0, 10.0, "96%"),
            RawPlayer("Ashleigh Gardner", "AR", 70.0, 9.5, "92%"),
            RawPlayer("Tahlia McGrath", "AR", 62.0, 9.0, "84%"),
            RawPlayer("Annabel Sutherland", "AR", 64.0, 9.0, "86%"),
            RawPlayer("Megan Schutt", "BOW", 64.0, 9.0, "87%"),
            RawPlayer("Georgia Wareham", "BOW", 58.0, 8.5, "79%"),
            RawPlayer("Alana King", "BOW", 56.0, 8.5, "75%"),
            RawPlayer("Darcie Brown", "BOW", 52.0, 8.5, "69%")
        ),
        "ENG-W" to listOf(
            RawPlayer("Amy Jones", "WK", 56.0, 8.5, "77%"),
            RawPlayer("Danni Wyatt-Hodge", "BAT", 62.0, 9.0, "85%"),
            RawPlayer("Sophia Dunkley", "BAT", 54.0, 8.5, "73%"),
            RawPlayer("Maia Bouchier", "BAT", 56.0, 8.5, "76%"),
            RawPlayer("Nat Sciver-Brunt", "AR", 74.0, 10.0, "94%"),
            RawPlayer("Alice Capsey", "AR", 60.0, 9.0, "82%"),
            RawPlayer("Charlie Dean", "AR", 58.0, 8.5, "79%"),
            RawPlayer("Sophie Ecclestone", "BOW", 72.0, 9.5, "93%"),
            RawPlayer("Lauren Bell", "BOW", 58.0, 8.5, "78%"),
            RawPlayer("Sarah Glenn", "BOW", 56.0, 8.5, "75%"),
            RawPlayer("Kate Cross", "BOW", 52.0, 8.5, "69%")
        ),
        "SA-W" to listOf(
            RawPlayer("Sinalo Jafta", "WK", 46.0, 8.0, "61%"),
            RawPlayer("Laura Wolvaardt", "BAT", 72.0, 10.0, "93%"),
            RawPlayer("Tazmin Brits", "BAT", 62.0, 9.0, "84%"),
            RawPlayer("Anneke Bosch", "BAT", 54.0, 8.5, "73%"),
            RawPlayer("Marizanne Kapp", "AR", 74.0, 9.5, "94%"),
            RawPlayer("Chloe Tryon", "AR", 58.0, 9.0, "80%"),
            RawPlayer("Nadine de Klerk", "AR", 60.0, 9.0, "82%"),
            RawPlayer("Nonkululeko Mlaba", "BOW", 62.0, 9.0, "85%"),
            RawPlayer("Ayabonga Khaka", "BOW", 58.0, 8.5, "78%"),
            RawPlayer("Masabata Klaas", "BOW", 50.0, 8.0, "66%"),
            RawPlayer("Tumi Sekhukhune", "BOW", 48.0, 8.0, "61%")
        ),
        "NZ-W" to listOf(
            RawPlayer("Izzy Gaze", "WK", 46.0, 8.0, "60%"),
            RawPlayer("Suzie Bates", "BAT", 64.0, 9.0, "87%"),
            RawPlayer("Maddy Green", "BAT", 54.0, 8.5, "73%"),
            RawPlayer("Georgia Plimmer", "BAT", 50.0, 8.0, "66%"),
            RawPlayer("Amelia Kerr", "AR", 76.0, 10.0, "96%"),
            RawPlayer("Sophie Devine", "AR", 70.0, 9.5, "92%"),
            RawPlayer("Brooke Halliday", "AR", 52.0, 8.5, "70%"),
            RawPlayer("Lea Tahuhu", "BOW", 60.0, 9.0, "82%"),
            RawPlayer("Jess Kerr", "BOW", 58.0, 8.5, "79%"),
            RawPlayer("Eden Carson", "BOW", 56.0, 8.5, "75%"),
            RawPlayer("Fran Jonas", "BOW", 50.0, 8.0, "65%")
        ),
        "WI-W" to listOf(
            RawPlayer("Shemaine Campbelle", "WK", 50.0, 8.5, "68%"),
            RawPlayer("Stafanie Taylor", "BAT", 60.0, 9.0, "82%"),
            RawPlayer("Qiana Joseph", "BAT", 52.0, 8.5, "71%"),
            RawPlayer("Hayley Matthews", "AR", 76.0, 10.0, "96%"),
            RawPlayer("Deandra Dottin", "AR", 68.0, 9.5, "90%"),
            RawPlayer("Chinelle Henry", "AR", 58.0, 8.5, "79%"),
            RawPlayer("Zaida James", "AR", 50.0, 8.0, "66%"),
            RawPlayer("Afy Fletcher", "BOW", 60.0, 9.0, "83%"),
            RawPlayer("Karishma Ramharack", "BOW", 56.0, 8.5, "76%"),
            RawPlayer("Shamilia Connell", "BOW", 52.0, 8.5, "70%"),
            RawPlayer("Ashmini Munisar", "BOW", 48.0, 8.0, "62%")
        ),
        "PAK-W" to listOf(
            RawPlayer("Muneeba Ali", "WK", 56.0, 8.5, "78%"),
            RawPlayer("Sidra Amin", "BAT", 58.0, 9.0, "81%"),
            RawPlayer("Gull Feroza", "BAT", 50.0, 8.0, "67%"),
            RawPlayer("Nida Dar", "AR", 66.0, 9.5, "90%"),
            RawPlayer("Fatima Sana", "AR", 64.0, 9.0, "87%"),
            RawPlayer("Aliya Riaz", "AR", 54.0, 8.5, "74%"),
            RawPlayer("Omaima Sohail", "AR", 50.0, 8.5, "68%"),
            RawPlayer("Sadia Iqbal", "BOW", 64.0, 9.0, "86%"),
            RawPlayer("Nashra Sandhu", "BOW", 58.0, 8.5, "79%"),
            RawPlayer("Tuba Hassan", "BOW", 54.0, 8.5, "73%"),
            RawPlayer("Diana Baig", "BOW", 52.0, 8.5, "70%")
        ),
        "SL-W" to listOf(
            RawPlayer("Anushka Sanjeewani", "WK", 48.0, 8.0, "64%"),
            RawPlayer("Vishmi Gunaratne", "BAT", 56.0, 8.5, "77%"),
            RawPlayer("Harshitha Samarawickrama", "BAT", 60.0, 9.0, "83%"),
            RawPlayer("Nilakshika Silva", "BAT", 52.0, 8.5, "71%"),
            RawPlayer("Chamari Athapaththu", "AR", 76.0, 10.0, "96%"),
            RawPlayer("Kavisha Dilhari", "AR", 64.0, 9.0, "87%"),
            RawPlayer("Udeshika Prabodhani", "BOW", 56.0, 8.5, "76%"),
            RawPlayer("Inoshi Priyadharshani", "BOW", 54.0, 8.5, "73%"),
            RawPlayer("Sugandika Kumari", "BOW", 52.0, 8.5, "70%"),
            RawPlayer("Sachini Nisansala", "BOW", 48.0, 8.0, "62%"),
            RawPlayer("Achini Kulasuriya", "BOW", 46.0, 8.0, "59%")
        ),
        "BAN-W" to listOf(
            RawPlayer("Nigar Sultana", "WK", 62.0, 9.0, "86%"),
            RawPlayer("Murshida Khatun", "BAT", 52.0, 8.5, "72%"),
            RawPlayer("Sobhana Mostary", "BAT", 50.0, 8.0, "68%"),
            RawPlayer("Shorna Akter", "AR", 58.0, 8.5, "79%"),
            RawPlayer("Ritu Moni", "AR", 54.0, 8.5, "74%"),
            RawPlayer("Fahima Khatun", "AR", 52.0, 8.5, "71%"),
            RawPlayer("Rabeya Khan", "AR", 60.0, 9.0, "83%"),
            RawPlayer("Nahida Akter", "BOW", 64.0, 9.0, "87%"),
            RawPlayer("Marufa Akter", "BOW", 60.0, 9.0, "82%"),
            RawPlayer("Jahanara Alam", "BOW", 52.0, 8.5, "70%"),
            RawPlayer("Sultana Khatun", "BOW", 50.0, 8.0, "65%")
        ),
        "CSK" to listOf(
            RawPlayer("MS Dhoni", "WK", 58.0, 9.0, "89%"),
            RawPlayer("Devon Conway", "WK", 60.0, 9.0, "83%"),
            RawPlayer("Ruturaj Gaikwad", "BAT", 68.0, 9.5, "92%"),
            RawPlayer("Shivam Dube", "BAT", 62.0, 9.0, "85%"),
            RawPlayer("Rachin Ravindra", "AR", 64.0, 9.0, "87%"),
            RawPlayer("Ravindra Jadeja", "AR", 66.0, 9.5, "90%"),
            RawPlayer("Sam Curran", "AR", 56.0, 8.5, "76%"),
            RawPlayer("Ravichandran Ashwin", "AR", 54.0, 8.5, "73%"),
            RawPlayer("Matheesha Pathirana", "BOW", 66.0, 9.5, "89%"),
            RawPlayer("Noor Ahmad", "BOW", 60.0, 9.0, "82%"),
            RawPlayer("Khaleel Ahmed", "BOW", 54.0, 8.5, "74%")
        ),
        "MI" to listOf(
            RawPlayer("Ryan Rickelton", "WK", 54.0, 8.5, "75%"),
            RawPlayer("Rohit Sharma", "BAT", 68.0, 9.5, "91%"),
            RawPlayer("Suryakumar Yadav", "BAT", 72.0, 10.0, "94%"),
            RawPlayer("Tilak Varma", "BAT", 62.0, 9.0, "85%"),
            RawPlayer("Hardik Pandya", "AR", 70.0, 9.5, "93%"),
            RawPlayer("Will Jacks", "AR", 58.0, 8.5, "79%"),
            RawPlayer("Mitchell Santner", "AR", 56.0, 8.5, "76%"),
            RawPlayer("Jasprit Bumrah", "BOW", 76.0, 10.0, "96%"),
            RawPlayer("Trent Boult", "BOW", 66.0, 9.5, "88%"),
            RawPlayer("Deepak Chahar", "BOW", 54.0, 8.5, "73%"),
            RawPlayer("Allah Ghazanfar", "BOW", 52.0, 8.5, "70%")
        ),
        "RCB" to listOf(
            RawPlayer("Phil Salt", "WK", 64.0, 9.0, "87%"),
            RawPlayer("Jitesh Sharma", "WK", 50.0, 8.5, "68%"),
            RawPlayer("Virat Kohli", "BAT", 76.0, 10.0, "96%"),
            RawPlayer("Rajat Patidar", "BAT", 60.0, 9.0, "83%"),
            RawPlayer("Tim David", "BAT", 54.0, 8.5, "74%"),
            RawPlayer("Liam Livingstone", "AR", 62.0, 9.0, "85%"),
            RawPlayer("Krunal Pandya", "AR", 56.0, 8.5, "76%"),
            RawPlayer("Romario Shepherd", "AR", 52.0, 8.5, "70%"),
            RawPlayer("Josh Hazlewood", "BOW", 64.0, 9.0, "86%"),
            RawPlayer("Bhuvneshwar Kumar", "BOW", 58.0, 8.5, "79%"),
            RawPlayer("Yash Dayal", "BOW", 52.0, 8.5, "71%")
        ),
        "KKR" to listOf(
            RawPlayer("Quinton de Kock", "WK", 62.0, 9.0, "85%"),
            RawPlayer("Rahmanullah Gurbaz", "WK", 56.0, 8.5, "76%"),
            RawPlayer("Rinku Singh", "BAT", 62.0, 9.0, "86%"),
            RawPlayer("Venkatesh Iyer", "BAT", 60.0, 9.0, "82%"),
            RawPlayer("Ajinkya Rahane", "BAT", 52.0, 8.5, "70%"),
            RawPlayer("Sunil Narine", "AR", 74.0, 10.0, "95%"),
            RawPlayer("Andre Russell", "AR", 70.0, 9.5, "92%"),
            RawPlayer("Varun Chakaravarthy", "BOW", 66.0, 9.0, "88%"),
            RawPlayer("Harshit Rana", "BOW", 58.0, 8.5, "79%"),
            RawPlayer("Anrich Nortje", "BOW", 58.0, 8.5, "77%"),
            RawPlayer("Spencer Johnson", "BOW", 52.0, 8.5, "70%")
        ),
        "SRH" to listOf(
            RawPlayer("Heinrich Klaasen", "WK", 72.0, 9.5, "94%"),
            RawPlayer("Ishan Kishan", "WK", 60.0, 9.0, "83%"),
            RawPlayer("Travis Head", "BAT", 74.0, 10.0, "95%"),
            RawPlayer("Abhishek Sharma", "BAT", 68.0, 9.5, "91%"),
            RawPlayer("Nitish Kumar Reddy", "AR", 62.0, 9.0, "85%"),
            RawPlayer("Kamindu Mendis", "AR", 52.0, 8.5, "70%"),
            RawPlayer("Pat Cummins", "BOW", 66.0, 9.5, "89%"),
            RawPlayer("Mohammed Shami", "BOW", 64.0, 9.0, "86%"),
            RawPlayer("Harshal Patel", "BOW", 58.0, 8.5, "78%"),
            RawPlayer("Rahul Chahar", "BOW", 52.0, 8.5, "71%"),
            RawPlayer("Adam Zampa", "BOW", 56.0, 8.5, "75%")
        ),
        "RR" to listOf(
            RawPlayer("Sanju Samson", "WK", 68.0, 9.5, "91%"),
            RawPlayer("Dhruv Jurel", "WK", 52.0, 8.5, "71%"),
            RawPlayer("Yashasvi Jaiswal", "BAT", 70.0, 9.5, "93%"),
            RawPlayer("Shimron Hetmyer", "BAT", 56.0, 8.5, "77%"),
            RawPlayer("Riyan Parag", "AR", 64.0, 9.0, "87%"),
            RawPlayer("Wanindu Hasaranga", "AR", 64.0, 9.0, "86%"),
            RawPlayer("Nitish Rana", "AR", 54.0, 8.5, "74%"),
            RawPlayer("Jofra Archer", "BOW", 64.0, 9.0, "85%"),
            RawPlayer("Maheesh Theekshana", "BOW", 58.0, 8.5, "78%"),
            RawPlayer("Sandeep Sharma", "BOW", 56.0, 8.5, "76%"),
            RawPlayer("Tushar Deshpande", "BOW", 50.0, 8.0, "66%")
        ),
        "DC" to listOf(
            RawPlayer("KL Rahul", "WK", 66.0, 9.5, "90%"),
            RawPlayer("Abishek Porel", "WK", 50.0, 8.0, "67%"),
            RawPlayer("Faf du Plessis", "BAT", 60.0, 9.0, "82%"),
            RawPlayer("Jake Fraser-McGurk", "BAT", 58.0, 8.5, "79%"),
            RawPlayer("Tristan Stubbs", "BAT", 60.0, 9.0, "83%"),
            RawPlayer("Axar Patel", "AR", 66.0, 9.5, "89%"),
            RawPlayer("Ashutosh Sharma", "AR", 52.0, 8.5, "70%"),
            RawPlayer("Mitchell Starc", "BOW", 66.0, 9.5, "88%"),
            RawPlayer("Kuldeep Yadav", "BOW", 64.0, 9.0, "86%"),
            RawPlayer("T Natarajan", "BOW", 58.0, 8.5, "78%"),
            RawPlayer("Mukesh Kumar", "BOW", 52.0, 8.5, "71%")
        ),
        "PBKS" to listOf(
            RawPlayer("Josh Inglis", "WK", 56.0, 8.5, "76%"),
            RawPlayer("Prabhsimran Singh", "WK", 52.0, 8.5, "71%"),
            RawPlayer("Shreyas Iyer", "BAT", 66.0, 9.5, "90%"),
            RawPlayer("Shashank Singh", "BAT", 58.0, 8.5, "79%"),
            RawPlayer("Glenn Maxwell", "AR", 64.0, 9.0, "87%"),
            RawPlayer("Marcus Stoinis", "AR", 62.0, 9.0, "84%"),
            RawPlayer("Marco Jansen", "AR", 60.0, 9.0, "81%"),
            RawPlayer("Arshdeep Singh", "BOW", 66.0, 9.5, "89%"),
            RawPlayer("Yuzvendra Chahal", "BOW", 64.0, 9.0, "86%"),
            RawPlayer("Lockie Ferguson", "BOW", 56.0, 8.5, "75%"),
            RawPlayer("Harpreet Brar", "BOW", 50.0, 8.0, "66%")
        ),
        "GT" to listOf(
            RawPlayer("Jos Buttler", "WK", 70.0, 9.5, "92%"),
            RawPlayer("Shubman Gill", "BAT", 72.0, 10.0, "94%"),
            RawPlayer("Sai Sudharsan", "BAT", 64.0, 9.0, "86%"),
            RawPlayer("Glenn Phillips", "BAT", 56.0, 8.5, "76%"),
            RawPlayer("Rashid Khan", "AR", 72.0, 9.5, "93%"),
            RawPlayer("Washington Sundar", "AR", 54.0, 8.5, "73%"),
            RawPlayer("Rahul Tewatia", "AR", 50.0, 8.0, "67%"),
            RawPlayer("Kagiso Rabada", "BOW", 64.0, 9.0, "86%"),
            RawPlayer("Mohammed Siraj", "BOW", 62.0, 9.0, "84%"),
            RawPlayer("Prasidh Krishna", "BOW", 54.0, 8.5, "72%"),
            RawPlayer("Sai Kishore", "BOW", 52.0, 8.5, "69%")
        ),
        "LSG" to listOf(
            RawPlayer("Rishabh Pant", "WK", 70.0, 9.5, "93%"),
            RawPlayer("Nicholas Pooran", "WK", 72.0, 10.0, "94%"),
            RawPlayer("David Miller", "BAT", 58.0, 9.0, "80%"),
            RawPlayer("Ayush Badoni", "BAT", 52.0, 8.5, "71%"),
            RawPlayer("Aiden Markram", "AR", 60.0, 9.0, "82%"),
            RawPlayer("Mitchell Marsh", "AR", 62.0, 9.0, "84%"),
            RawPlayer("Abdul Samad", "AR", 48.0, 8.0, "63%"),
            RawPlayer("Ravi Bishnoi", "BOW", 62.0, 9.0, "85%"),
            RawPlayer("Mayank Yadav", "BOW", 60.0, 9.0, "81%"),
            RawPlayer("Avesh Khan", "BOW", 54.0, 8.5, "73%"),
            RawPlayer("Mohsin Khan", "BOW", 52.0, 8.5, "69%")
        ),
        "IND-U19" to listOf(
            RawPlayer("Abhigyan Kundu", "WK", 52.0, 8.5, "74%"),
            RawPlayer("Vaibhav Suryavanshi", "BAT", 68.0, 9.5, "92%"),
            RawPlayer("Ayush Mhatre", "BAT", 64.0, 9.0, "88%"),
            RawPlayer("Andre Siddarth", "BAT", 56.0, 8.5, "77%"),
            RawPlayer("KP Karthikeya", "BAT", 50.0, 8.0, "68%"),
            RawPlayer("Mohamed Amaan", "AR", 58.0, 8.5, "80%"),
            RawPlayer("Nikhil Kumar", "AR", 54.0, 8.5, "73%"),
            RawPlayer("Hardik Raj", "AR", 52.0, 8.5, "70%"),
            RawPlayer("Yudhajit Guha", "BOW", 60.0, 9.0, "82%"),
            RawPlayer("Samarth Nagaraj", "BOW", 56.0, 8.5, "76%"),
            RawPlayer("Chetan Sharma", "BOW", 54.0, 8.5, "72%")
        ),
        "AUS-U19" to listOf(
            RawPlayer("Ryan Hicks", "WK", 50.0, 8.5, "70%"),
            RawPlayer("Harry Dixon", "BAT", 64.0, 9.0, "87%"),
            RawPlayer("Sam Konstas", "BAT", 68.0, 9.5, "91%"),
            RawPlayer("Hugh Weibgen", "BAT", 60.0, 9.0, "83%"),
            RawPlayer("Harjas Singh", "BAT", 54.0, 8.5, "74%"),
            RawPlayer("Oliver Peake", "AR", 58.0, 8.5, "79%"),
            RawPlayer("Aidan O'Connor", "AR", 54.0, 8.5, "73%"),
            RawPlayer("Tom Straker", "BOW", 62.0, 9.0, "85%"),
            RawPlayer("Mahli Beardman", "BOW", 64.0, 9.0, "88%"),
            RawPlayer("Callum Vidler", "BOW", 60.0, 9.0, "82%"),
            RawPlayer("Charlie Anderson", "BOW", 52.0, 8.0, "68%")
        )
    )

    private fun resolveTeamKey(rawCode: String, category: String): String {
        val clean = rawCode.trim().uppercase()
        val base = when (clean) {
            "INDIA", "IND" -> "IND"
            "AUSTRALIA", "AUS" -> "AUS"
            "ENGLAND", "ENG" -> "ENG"
            "PAKISTAN", "PAK" -> "PAK"
            "SOUTH AFRICA", "SA", "RSA" -> "SA"
            "NEW ZEALAND", "NZ" -> "NZ"
            "SRI LANKA", "SL" -> "SL"
            "BANGLADESH", "BAN" -> "BAN"
            "AFGHANISTAN", "AFG" -> "AFG"
            "WEST INDIES", "WI" -> "WI"
            "IRELAND", "IRE" -> "IRE"
            "ZIMBABWE", "ZIM" -> "ZIM"
            "NETHERLANDS", "NED", "HOLLAND" -> "NED"
            "SCOTLAND", "SCO" -> "SCO"
            "NEPAL", "NEP" -> "NEP"
            "UAE", "UNITED ARAB EMIRATES" -> "UAE"
            "USA", "UNITED STATES", "AMERICA" -> "USA"
            "NAMIBIA", "NAM" -> "NAM"
            "OMAN", "OMN" -> "OMN"
            "CANADA", "CAN" -> "CAN"
            "CHENNAI", "CSK" -> "CSK"
            "MUMBAI", "MI" -> "MI"
            "BANGALORE", "BENGALURU", "RCB" -> "RCB"
            "KOLKATA", "KKR" -> "KKR"
            "HYDERABAD", "SRH" -> "SRH"
            "RAJASTHAN", "RR" -> "RR"
            "DELHI", "DC" -> "DC"
            "PUNJAB", "PBKS" -> "PBKS"
            "GUJARAT", "GT" -> "GT"
            "LUCKNOW", "LSG" -> "LSG"
            else -> clean
        }

        if (squads.containsKey(base)) {
            if (category.equals("WOMEN", ignoreCase = true) && squads.containsKey("$base-W")) {
                return "$base-W"
            }
            if (category.equals("UNDER-19", ignoreCase = true) && squads.containsKey("$base-U19")) {
                return "$base-U19"
            }
            return base
        }
        return base
    }

    fun buildSquadForMatch(match: MatchItem): List<PlayerItem> {
        val keyA = resolveTeamKey(match.teamA, match.category)
        val keyB = resolveTeamKey(match.teamB, match.category)

        val squadA = squads[keyA] ?: generateFallbackSquad(keyA)
        val squadB = squads[keyB] ?: generateFallbackSquad(keyB)

        val combined = mutableListOf<PlayerItem>()
        squadA.forEachIndexed { idx, rp ->
            combined.add(PlayerItem("${keyA}_$idx", rp.name, keyA, rp.role, rp.points, rp.credits, rp.sel))
        }
        squadB.forEachIndexed { idx, rp ->
            combined.add(PlayerItem("${keyB}_$idx", rp.name, keyB, rp.role, rp.points, rp.credits, rp.sel))
        }
        return combined
    }

    private fun generateFallbackSquad(code: String): List<RawPlayer> {
        return listOf(
            RawPlayer("$code Keeper 1", "WK", 48.0, 8.5, "78%"),
            RawPlayer("$code Keeper 2", "WK", 36.0, 8.0, "51%"),
            RawPlayer("$code Star Opener", "BAT", 64.0, 9.5, "89%"),
            RawPlayer("$code Top Order", "BAT", 54.0, 9.0, "77%"),
            RawPlayer("$code Middle Bat", "BAT", 46.0, 8.5, "64%"),
            RawPlayer("$code Finisher", "BAT", 42.0, 8.0, "55%"),
            RawPlayer("$code All-Rounder 1", "AR", 62.0, 9.5, "86%"),
            RawPlayer("$code All-Rounder 2", "AR", 50.0, 8.5, "71%"),
            RawPlayer("$code All-Rounder 3", "AR", 44.0, 8.0, "58%"),
            RawPlayer("$code Lead Pacer", "BOW", 64.0, 9.5, "88%"),
            RawPlayer("$code Strike Spinner", "BOW", 52.0, 8.5, "73%"),
            RawPlayer("$code Death Bowler", "BOW", 46.0, 8.0, "62%")
        )
    }
}
