# CM3147

Brielle Davis - 2419267

Kotlin Android App Assessment

Overview:
Based on my CE2000 Web Application, originally wrote in JavaScript(html/css) - creating a mobile version using Kotlin.
Pregnancy baby preparation tool for tracking stock and needed supplies for expecting mothers, providing a clear visual of these goals. Additional feature of baby name recommendations that can be viewed by gender. 

MUST:
App contains a login in screen, home page, inventory page, baby name recommendation page, and a profile page. Every page has at least on interactive feature, such as a button or text input. For example, the Inventory page allows users to change quantities of items they have or need, as well as contains a button that triggers a form to add their own desired item to the list. 

SHOULD: 
Baby Names uses a LazyColumn for it's card and text features that populate the Baby Names API info. Navigation is achieved through the bar on the bottom of the screen with it's appropriately labelled pages. API previously mentioned. Many error messages exist throughout app, including "invalid username or password" for the login and "failed to load names" for the API.

COULD:
Room database is used for user profiles. Uses Kotlin Kandy to create data chart. Uses Free Baby Name API for webcall.

WireFrames:
No wireframes were used for this project, because it was based off my own original project for CE2000. 
<img width="805" height="448" alt="image" src="https://github.com/user-attachments/assets/4de53bb2-8d60-41e0-9d82-420a27d91395" />

Compose UI Structure:
The text, card, column, and spacer composables are used extensively throughout pages.

State Hoisting:
PieChart, InventoryEditScreen, and AppBar are examples of stateless composables. MyApplicationApp is the primary state holder. Most composables are using remember and mutableStateOf to manage state.

Schemas: 
UserEntity is as follows -     
    val username: String,

    val password: String,

    val momsName: String,

    val babysName: String,

    val babyGender: String,

    val dueDate: String

InventoryItem is as follows -

    val name: String,

    var currentAmount: Int,

    var targetAmount: Int

API returns JSON payload in string array. Kotlin DF converts the JSON to a column.

Data Privacy and Permissions:
The only permissions the app requires is android.permission.INTERNET. Therefore complient with Principle of Least Privilege, requesting minimal permisions.

The only information the app stores is Username, Mother's name, Baby's name, Baby gender, and Due date. Only Username and Mother's name are mandatory, the others are optional. No profile information is transmitted to external services.

Currently API KEY is hard coded, which could pose a risk.

Tools:
Kotlin Kandy was a big help with a lot of this code, from the dataframes to the piechart. I will attach a link for the pie chart I used as the skeleton of mine.  https://kotlin.github.io/kandy/pie-guide.html#improve-appearance

AI USAGE:
AI was used heavily with error handling. One of the most used sections was implementing Room. I was having repeated struggles getting it to work and was getting unresolved references that would break my code. I ran it repeatedly through gemini-3.5-flash in Android studio, it would make changes to my gradle and toml, or my userEntity, but couldn't resolve the reference error despite regenerating my code several times. I found this then became an issue of it touching things I didn't want it to touch and then struggled to figure out exactly what had been changed so that I could undo it. I eventually restored my code pre-room implementation and got it working in ways I still cannot totally figure out what was different, but am fairly certain had to do with AI adjusting dependencies. AI was also heavily used in the creation of making my Baby Name recommendations screen. It was originally a button and plain text. I prompted Copilot "how do i make this more visually appealing as baby name recommendations for expecting mothers". It created the format of the girl vs boy buttons and the hearts with the names. It however formatted weird so that their was a text overlay on half the name boxes, so I had to go in and removed that, as well as on each name tile it wrote "Baby name recommendation" with a sparkle emoji, which just was weird and repetitive. Another big stategy I used with AI was just screenshotting my build error codes and pasting them into copilot or gemini so it would tell me in laymen's terms what was the issue and where it was coming from. 
