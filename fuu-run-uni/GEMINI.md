# GEMINI.md
虽然这个文档是用英文总结的，但和用户交流的时候要说中文
## Project Overview

This is a uni-app project for a campus delivery and errand service mobile application. It is built with Vue.js and is configured to be compiled for WeChat Mini Programs. The application allows users to place different types of orders (e.g., "帮取送", "帮买", "万能帮"), manage their profile and addresses, and apply to become a "runner". It uses the `nutui-uniapp` component library for its UI elements and Vuex for state management.

### Key Technologies

*   **Framework:** uni-app (Vue.js)
*   **UI Library:** nutui-uniapp
*   **State Management:** Vuex
*   **Target Platform:** WeChat Mini Program

### Architecture

The application is structured as a standard uni-app project:

*   `main.js`: The application entry point, which initializes the Vue instance and the Vuex store.
*   `App.vue`: The root component, which handles global application lifecycle events like `onLaunch` and `onShow`. It contains the initial login logic.
*   `pages.json`: Defines the application's pages, tab bar, and global styles.
*   `pages/`: Contains the application's pages, organized into `tabBar` pages and other pages under the `API` directory.
*   `store/index.js`: The Vuex store, which manages the application's state, including user information, school, configuration, and weather.
*   `request/`: Contains the application's API request logic.
*   `static/`: Contains static assets like images and fonts.

## Building and Running

### Prerequisites

*   Node.js and npm
*   HBuilderX
*   WeChat Developer Tools

### Running the Project

1.  **Install dependencies:**
    ```bash
    npm install
    ```

2.  **Run in HBuilderX:**
    *   Open the project in HBuilderX.
    *   In the top menu, go to `Run -> Run to Mini Program Simulator -> WeChat Developer Tools`.

    This will compile the project and open it in the WeChat Developer Tools.

### Building the Project

1.  **Open the project in HBuilderX.**
2.  **In the top menu, go to `Publish -> Publish to Mini Program -> WeChat`.**

This will create a production build of the project in the `unpackage/dist/build/mp-weixin` directory.

## Development Conventions

### Code Style

The project uses a standard Vue.js code style. The code is not strictly formatted, but it is generally consistent.

### State Management

The project uses Vuex for state management. The store is defined in `store/index.js` and contains state for `userInfo`, `currSchool`, `config`, and `weather`. Mutations are used to update the state.

### API Requests

API requests are handled in the `request/` directory. The `request/request.js` file contains a global request function that adds the base URL and authorization header to each request. The API endpoints are defined in the `request/apis/` directory.

### Routing

Routing is defined in `pages.json`. The file contains a list of all the pages in the application, as well as the tab bar configuration.
