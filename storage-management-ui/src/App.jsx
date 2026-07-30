import {

    BrowserRouter,

    Routes,

    Route

} from "react-router-dom";

import { ToastContainer } from "react-toastify";
import "react-toastify/dist/ReactToastify.css";

import Login from "./pages/Login/Login";
import Dashboard from "./pages/Dashboard/Dashboard";

import ProtectedRoute from "./routes/ProtectedRoute";

import MainLayout from "./layouts/MainLayout/MainLayout";

import Volumes from "./pages/Volumes/Volumes";

import Files from "./pages/Files/Files";

import Upload from "./pages/Upload/Upload";

function App() {

    return (

        <BrowserRouter>

    <Routes>

        <Route
            path="/"
            element={<Login />}
        />

        <Route
            element={
                <ProtectedRoute>
                    <MainLayout />
                </ProtectedRoute>
            }
        >

            <Route
                path="/dashboard"
                element={<Dashboard />}
            />

            <Route
                path="/volumes"
                element={<Volumes />}
            />

            <Route
                path="/files"
                element={<Files />}
            />

            <Route
                path="/upload"
                element={<Upload />}
            />

        </Route>

    </Routes>
    <ToastContainer
    position="top-right"
    autoClose={3000}
    hideProgressBar={false}
    newestOnTop
    closeOnClick
    pauseOnHover
    draggable
    theme="colored"
/>

</BrowserRouter>

    );

}

export default App;