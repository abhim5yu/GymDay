package com.gymday.data

/** The prompt the user pastes into any AI; the reply is what the Import screen understands. */
object PlanPrompt {
    const val TEXT = """You are my fitness coach. Build my weekly workout plan and nutrition plan, and reply ONLY in the exact format below, inside one code block, with no extra commentary.

ABOUT ME (edit this): age ___, weight ___ kg, height ___ cm, goal ___ (e.g. gain weight / lose fat), equipment ___ (e.g. none / dumbbells / gym), training days per week ___, diet ___ (veg / non-veg), country ___.

FORMAT RULES
- First line: GYMDAY PLAN
- Section [WORKOUTS]: one line per day, Monday to Sunday, all 7 days: Day | Split name. Use "Rest" for rest days.
- Under each training day, one line per exercise starting with "- ":
  - Name | SETSxREPS | weight: ... | muscles: ... | steps: step one; step two; step three | notes: ... | image: DIRECT_LINK
- SETSxREPS looks like 3x8-12.
- Leave out weight, notes or image if unknown. image must be a direct link to a .gif, .jpg, .png or .webp file. Never invent links; if you are not sure, leave image out.
- Section [NUTRITION]: one line per food starting with "- ":
  - Food | daily: amount per day | weekly: amount to buy per week | kcal: calories per day | protein: grams per day
- Plain text only. No tables, no bold, no extra sections.

EXAMPLE
GYMDAY PLAN
[WORKOUTS]
Monday | Upper Body
- Push-ups | 3x8-12 | weight: Bodyweight | muscles: Chest, Shoulders, Triceps | steps: Keep your body straight; Lower your chest; Push back up
- Backpack Rows | 3x10-12 | weight: Loaded backpack | muscles: Back, Biceps
Tuesday | Rest
[NUTRITION]
- Eggs | daily: 4 pcs | weekly: 28 pcs | kcal: 288 | protein: 25.2
- Rice | daily: 150 g raw | weekly: 1.05 kg | kcal: 518 | protein: 10.7"""
}
