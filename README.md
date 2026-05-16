## Grama-Suvidha Portal: Mock API & Data Structure

This application uses a local JSON file to simulate an API response for rural infrastructure projects. On the first launch, this data is parsed and cached locally using Android Room Database for full offline support.

### Mock JSON Structure (`assets/projects.json`)
The application expects an array of project objects with the following schema:

{
"id": "P001",
"name": "Main Road Repair",
"budget": "2,50,000",
"status": "In Progress",
"completion_percent": 55,
"start_date": "2025-01-10",
"expected_end": "2025-06-30",
"description": "Repair of 1.2 km stretch near the market.",
"before_image": "road_before",
"after_image": "road_after"
}

### Database Caching (Room DB)
* **Projects Table:** Stores the parsed JSON data allowing the app to function without an internet connection.
* **Issue Reports Table:** Stores citizen feedback locally, ensuring reports are not lost if submitted offline.
*