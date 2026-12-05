package com.gymday.data

/** Prompt copied into any AI; its JSON reply can be pasted directly into GymDay. */
object PlanPrompt {
    const val TEXT = """Create a complete personalized fitness and nutrition plan from my requirements.

Return ONLY valid JSON. No Markdown fences, comments, trailing commas or explanations.

Use this structure:
{
  "plan": {
    "name": "Plan name",
    "goal": "Fitness goal",
    "experience": "Beginner",
    "duration": "8 weeks"
  },
  "workouts": [
    {
      "day": "Monday",
      "focus": "Upper Body",
      "activities": [
        {
          "name": "Push-ups",
          "type": "strength",
          "sets": 3,
          "reps": 12,
          "weight": { "value": 0, "unit": "kg", "type": "bodyweight" },
          "equipment": [],
          "notes": "Keep your body straight."
        },
        {
          "name": "Jogging",
          "type": "cardio",
          "duration_minutes": 20,
          "distance_km": 2,
          "notes": "Maintain a comfortable pace."
        }
      ]
    }
  ],
  "nutrition": {
    "daily_calories": 2500,
    "daily_protein_g": 120,
    "meals": [
      {
        "name": "Breakfast",
        "time": "08:00",
        "foods": [
          { "name": "Oats", "quantity": 100, "unit": "g", "notes": "Cook with milk." }
        ]
      }
    ],
    "shopping_list": [
      {
        "name": "Oats",
        "daily_quantity": 100,
        "weekly_quantity": 700,
        "unit": "g",
        "category": "Grains"
      }
    ]
  }
}

RULES:
- Adapt the plan to the user's actual goal, experience, equipment, schedule and limitations.
- Support strength training, home workouts, calisthenics, jogging, running, cycling, sports, cardio, mobility and stretching.
- Strength activities can use sets, reps, weight and equipment.
- Cardio can use duration_minutes and distance_km.
- Circuits can use rounds, exercises and rest_seconds.
- Include only relevant fields. Do not force cardio into sets and reps.
- Use day names Monday through Sunday. Use an empty activities array for rest days.
- Include meals with food quantities and units.
- Include a separate shopping_list with daily_quantity and weekly_quantity.
- Do not duplicate shopping-list items.
- Never invent missing personal details, limitations or equipment.
- Use numbers for numeric values and strings for text.
- Ensure the JSON is valid.
- Include workouts and nutrition when requested. Use empty arrays if the user did not request or provide enough information for a section.

Generate the plan from the user's requirements."""
}
