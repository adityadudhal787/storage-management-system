import { useState } from "react";
import "./Login.css";
import { login } from "../../services/authService";
import mazakLogo from "../../assets/logo/mazak_logo.png";
import { useNavigate } from "react-router-dom";

function Login() {

    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const navigate = useNavigate();


    const handleLogin = async () => {

        try {

            const response = await login(username, password);

            console.log(response);

            localStorage.setItem(
                "accessToken",
                response.data.accessToken
            );

            localStorage.setItem(
                "username",
                response.data.username
            );

            localStorage.setItem(
                "role",
                response.data.role
            );
            
            navigate("/dashboard");

            alert("Login Successful");

        } catch (error) {

            console.error(error);

            alert("Invalid Username or Password");

        }

    };

    return (

        <div className="login-page">

            <div className="login-header">

                <img
                    src={mazakLogo}
                    alt="Mazak"
                    className="mazak-logo"
                />

            </div>

            <div className="login-container">

                <div className="login-card">

                    <h1>Storage Management System</h1>

                    <input
                        type="text"
                        placeholder="Username"
                        value={username}
                        onChange={(e) => setUsername(e.target.value)}
                    />

                    <input
                        type="password"
                        placeholder="Password"
                        value={password}
                        onChange={(e) => setPassword(e.target.value)}
                    />

                    <button onClick={handleLogin}>
                        Login
                    </button>

                </div>

            </div>

        </div>

    );

}

export default Login;