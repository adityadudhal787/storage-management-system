import "./Navbar.css";
import mazakLogo from "../../assets/logo/mazak_logo.png";

import { useNavigate } from "react-router-dom";
import { logout } from "../../services/authService";

function Navbar() {

    const username = localStorage.getItem("username");
    const navigate = useNavigate();

    const handleLogout = async () => {

    try {

        await logout();

    } catch (error) {

        console.error(error);

    } finally {

        localStorage.removeItem("accessToken");
        localStorage.removeItem("username");

      navigate("/", { replace: true });

    }

};


    return (

        <header className="navbar">

            <div className="navbar-left">

                <img
                    src={mazakLogo}
                    alt="Mazak"
                    className="navbar-logo"
                />

                <h2 className="navbar-title">
                    Storage Management 
                </h2>

            </div>

            <div className="navbar-right">

                <span className="navbar-user">
                    {username}
                </span>
<button
    className="logout-btn"
    onClick={handleLogout}
>
    Logout
</button>

            </div>

        </header>

    );

}

export default Navbar;