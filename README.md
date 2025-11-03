Pokémon Explorer

Pokémon Explorer is an Android application built with Kotlin that allows users to explore Pokémon by type, search by name, and view their basic stats such as HP, Attack, and Defense. All data is fetched from the public PokeAPI.

Main Features:

* Browse Pokémon by type (Fire, Water, Grass, Electric, etc.)
* Search Pokémon by name
* View key stats: HP, Attack, and Defense
* Pagination support for smoother browsing
* Display of official Pokémon artwork
* Intro video splash screen when launching the app

Technologies Used:

* Kotlin
* Jetpack Compose for building the UI
* Retrofit and Gson for REST API communication
* Coroutines and StateFlow for asynchronous data handling
* Material Design 3 components
* Coil for image loading

Project Structure:

* data/api: contains Retrofit API definitions and response data classes
* data/repository: handles API calls and caching logic
* domain/model: data models such as PokemonItem and PokeType
* ui/components: reusable UI components (cards, dropdowns, search bar)
* ui/screen: main app screens (HomeScreen, DetailsScreen, Splash Screen)
* viewmodel: includes HomeViewModel that manages state and data loading
* MainActivity: entry point of the application

Data Source:
All Pokémon information is provided by PokeAPI ([https://pokeapi.co/](https://pokeapi.co/)).

