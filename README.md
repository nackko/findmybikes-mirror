It's been said that a long time ago, *there was an app called [#findmybikes](https://github.com/nackko/findmybikes "null").*

~~The passing of time~~ Forgetting to reply to an email led to the closing of the associated developer account and vanishing of [store presence](https://web.archive.org/web/20170228022425/https://play.google.com/store/apps/details?id=com.ludoscity.findmybikes).

**But the question remained: why do we have to use more than a single tap to find our bikes?**

In the never ending quest for an answer to this question, the Universe 🧟 brought it back from the dead 🧟 so...

# ...Welcome to #findmybikes, bikeshare made simple: from A to B in a single tap.

[![](get_it_on_google_play.svg){height=50px}](https://play.google.com/store/apps/details?id=city.ludos.findmybikes) [![](download_on_the_app_store.svg){height=50px}](https://apps.apple.com/app/findmybikes/id6749550866)



## Powered by the awesome [citybik.es](https://citybik.es/#about "null") project



## Objectives 🎯

#findmybikes objectives are twofold

1. **as a useful app**, enhancing the bike share user experience by automating the work of figuring out the best option, especially in times when service availability is constrained.
2. **as a portfolio app**, demonstrating my know how in terms of software development




## Functionalities 📱

* automatic **selection of the nearest shared mobility network**
* **search** feature with autosuggest
* trip recommendation calculation to **minimize total trip duration**
* original ui and ux  to present the **best trip at a glance**
* save a destination to your **favorites**
  * ***that's where the single tap feature really comes in***

## Technical aspect 🔨

### A note on AI 🤖

An assortment of AI technologies was used to develop this app. They proved most useful around **testing**, **algorithm design** as well as **gradle configuration**. AI was **NOT** used to redact this document as it would have been insufferable.

### General architecture 📐

This is a [Kotlin ](https://www.jetbrains.com/compose-multiplatform/)**[Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/) app**. It presently targets mobile platform (iOS & Android), *next in line is the web assembly one*.

It heavily leverages the multiplatform aspect of the technology by **sharing almost all the code between platforms, including UI code.**

It aims at following current **best practices in software development**.

As such,

* it integrates the **[clean architecture](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html) principles**. 🧼
* it implements the Model View ViewModel pattern ([MVVM](https://dilipp817.medium.com/understanding-mvvm-architecture-a-beginners-guide-to-model-view-viewmodel-8fb05c285710))
  * datasource --\> repository --\> usecase --\> viewmodel --\> view
  * follows best practices as outlined in Google's [guide to app architecture](https://developer.android.com/topic/architecture)
  * domain layer is fully implemented via use cases so they are reusable

### Backend

Right now it relies solely on the awesome [citybik.es api](https://api.citybik.es/v2/ "null").

One objective of the project it to builds a ktor based server for enhancing the api and integrate with the [Mobility Database](https://mobilitydatabase.org/)



### Technologies used 🛠️

#### App libraries 📚

* [kotlin flows](https://rockthejvm.com/articles/kotlin-101-flows): this is a **fully reactive** application
* [ktor ](https://klibs.io/project/ktorio/ktor)for the **network** layer
* [koin ](https://klibs.io/project/InsertKoinIO/koin)for **dependency injection**
* [SQLDelight ](https://klibs.io/project/sqldelight/sqldelight)for local **data persisting**
* [MapLibre ](https://maplibre.org/)for **map** display of [OpenStreetMap ](https://www.openstreetmap.org)data
  * that one was the biggest technical challenge, a bit more on that later
* [Compass ](https://klibs.io/project/jordond/compass)for **location** retrieval
* [Calf ](https://klibs.io/project/MohamedRejeb/Calf)for run time **permission**
* [Kermit ](https://klibs.io/project/touchlab/Kermit)for **logging**
* [BuildKonfig ](https://github.com/yshrsmz/BuildKonfig)for **build configuration**
* [AboutLibraries ](https://klibs.io/project/mikepenz/AboutLibraries)for **dependencies** information and license retrieval




#### Testing

In this multiplatform context, **tests are run with the Desktop target**.

For the exercise, they are written without using any mocking framework. There will be a complete rework to integrate [mockk](https://klibs.io/project/mockk/mockk).



#### CI/CD 📦

*Pipeline structure*

* **lint**
  * verifies code formatting
* **test**
  * run tests with [kover](https://kotlin.github.io/kotlinx-kover/gradle-plugin/ "null") producing JaCoCo compliant xml report
* **analyze**
  * SonarQube ingest the report as well as run static code analysis
    * result can be seen here: <https://sonarqube.ludos.city/dashboard?id=nackko_findmybikes_b73c424a-9108-4f91-a605-51d001e15abb>
* **release**
  * [semantic release](https://github.com/semantic-release/semantic-release) is used to automate the process
    * configuration file: <https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/release.config.js>
    * releases: <https://gitlab.ludos.city/nackko/findmybikes/-/releases>
  * build android aab
  * build ios ipa
* **publish**
  * Play Store
  * TestFlight
  * App Store

Complete configuration: <https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/.gitlab/ci.yml>



#### Localization 🌐

[Tolgee ](https://tolgee.io/)is used as the localisation platform with the [Tolgee cli](https://docs.tolgee.io/tolgee-cli) to pull the resources into the project.



## Highlights



### Reactive ui examples

#### SQLDelight flow integration:

* [datasource](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/framework/database/favorite/data/datasource/SqlDelightFavoriteDataSource.kt#L36)
  * a flow provided by SQLDelight that emits on table changes
* [repository](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/core/favorite/data/repository/FavoriteRepository.kt#L82)
* [usecase](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/core/favorite/domain/usecase/IsFavoriteDestinationFlowUseCase.kt)
* usage
  * **Map - to change marker visuals**
    * MapViewModel
      * [combine](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/feature/map/view/MapViewModel.kt#L84)
      * `flatMapLatest` flow operator is used to get a new flow when the selected destination changes
      * trip marker list [side effect](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/feature/map/view/MapViewModel.kt#L132)
        * [ui state emission](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/feature/map/view/MapViewModel.kt#L178)
    * MapUi
      * [observing code](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/feature/map/view/ui/MapUi.kt#L76)
  * **Trip recap - to change visual**
    * TripRecapViewModel
      * [combine](https://gitlab.ludos.city/nackko/findmybikes/-/blame/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/feature/triprecap/view/TripRecapViewModel.kt#L93)
      * [ui state emission](https://gitlab.ludos.city/nackko/findmybikes/-/blame/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/feature/triprecap/view/TripRecapViewModel.kt#L100)
    * [TripRecapUi](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/feature/triprecap/ui/TripRecapUi.kt#L39)
    * [TripRecapCard](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/feature/triprecap/ui/component/TripRecapCard.kt#L58)

#### Compass user location flow

* [datasource](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/framework/device/location/datasource/CompassUserLocationDataSource.kt#L27)
  * a flow provided by Compass which emit new user locations made distinct via the `.distinctUntilChanged()` flow operator
  * Compass specific type is mapped to a [domain entity](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/core/domain/location/entity/Coordinates.kt#L13)
* [repository](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/core/location/data/repository/LocationRepository.kt#L173)
  * to avoid similar locations to flow downstream, the flow is filtered via a custom `.distinctUntilFar(thresholdMeters: Double)` flow operator.
  * the data is mapped to a higher level [domain entity](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/core/location/domain/entity/TripStep.kt#L20)
* [usecase](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/core/mobility/domain/usecase/GetLocationUpdateFlow.kt#L14)
* usage
  * **Main interface (find) - to display a loading spinner (waiting on location fix)**
    * FindViewModel
      * [ui state emission](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/feature/find/view/FindViewModel.kt#L602)
    * FindUI
      * [destructuring](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/feature/find/ui/FindUi.kt#L201)
      * [observing](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/feature/find/ui/FindUi.kt#L427)
  * **Origin List - to sort items**
    * OriginListViewModel
      * [sorting](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/feature/originlist/view/OriginListViewModel.kt#L356)
      * [ui state emission](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/feature/originlist/view/OriginListViewModel.kt#L361)
    * OriginListUi
      * [destructuring](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/feature/originlist/ui/OriginListUi.kt#L76)
      * [observing](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/core/list/ui/component/ListRouletteItem.kt#L35)
  * **Other use cases**
    * [AutoSelectTripOriginStationUseCase ](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/core/location/domain/usecase/AutoSelectTripOriginStationUseCase.kt#L30)
    * [Get20BestTripListUseCase](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/core/location/domain/usecase/Get20BestTripListUseCase.kt)
    * [GetTripFlowUseCase](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/src/commonMain/kotlin/city/ludos/findmybikes/core/location/domain/usecase/GetTripFlowUseCase.kt#L28)

### expect/actual

The project leverages this[ kotlin mechanism](https://www.jetbrains.com/help/kotlin-multiplatform-dev/multiplatform-expect-actual.html) to provide platform specific bits where required.



### Secrets 🤫

The various secrets required for building and deploying the application are **securely stored in the git repository** by doing the following

* generate a secret key and an initial vector
* encrypt the original file
* commit the encrypted file
* use the key and vector as variables during the build process to decrypt via a gradle task
  * <https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/build.gradle.kts#L395>

**More detailed information** including the key generation and encryption gradle tasks is visible here: <https://youtrack.ludos.city/issue/FMB-30>



### Store publishing

Play Store: via the [gradle-play-publisher](https://github.com/Triple-T/gradle-play-publisher) gradle plugin

* configuration: <https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/composeApp/build.gradle.kts#L579>

TestFlight / Apple Store: using [fastlane](https://fastlane.tools/)

* configuration: <https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/iosApp/fastlane/Fastfile>


### MapLibre integration 🗺️

*Because the multiplatform version of MapLibre does not support the webAssembly target, it is integrated at the platform level*. Configuraiton is pretty simple for the Android part however the iOS counterpart required a bit more work.

* a [dedicated module](https://gitlab.ludos.city/nackko/findmybikes/-/tree/main/maplibreInterop) to generate the kotlin bindings for the underlying Objective-C code
* gradle [advanced configuration](https://gitlab.ludos.city/nackko/findmybikes/-/blob/main/build.gradle.kts#L141)
  * export the integration as a framework
  * copy it to the correct location during iOS export and archiving
  * unsign the auto generated multiplatform framework
  * bundle both the multiplatform framework and the MapLibre one
  * sign the result

### Project management 💼

[YouTrack](https://youtrack.ludos.city/issues?q=project:%20%7Bfindmybikes%20rewrite%7D) for defining user stories and associated task (loosely agile based)



## Infrastructure



* [GitLab](https://about.gitlab.com/): <https://findmybikes.ludos.city>
* [SonarQube](https://www.sonarsource.com/products/sonarqube/): <https://sonarqube.ludos.city>
* [Tolgee](https://tolgee.io/): <https://tolgee.ludos.city>
* [YouTrack](https://www.jetbrains.com/youtrack/): <https://youtrack.ludos.city>




* [Nginx proxy manager](https://nginxproxymanager.com/)
* [Grafana](https://grafana.com/)




Self-hosted via [Docker Compose](https://docs.docker.com/compose/), the full stack is visible here: <https://gitlab.ludos.city/nackko/docker-stack>
Note that the README is outdated.



## Special thanks 💖💖

Here are the people without which this project would not exist

* **[eskerda](https://eskerda.com/)**
  * *For the awesome api and original idea of a bike share app with more than a map.*
* **Manue**
  * *For the voice messages relay and unwavering support throughout the year.*
* **Tim**
  * *For the walks, the laughs, the numerous TestFlight sessions, jetset testing and great ux/ui advices.*
* **Issa**
  * *For the long calls, the support and the cheers.*
* **Julien**
  * *For the super awesome sharing and early European testing.*
* **All my testers**
  * *For the CPU cycles and crash reports.*

#### #findmybikes is made with \<3 from Montréal