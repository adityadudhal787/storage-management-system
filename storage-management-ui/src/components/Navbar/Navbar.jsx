import "./Navbar.css";
import mazakLogo from "../../assets/logo/mazak_logo.png";

function Navbar() {

    const username = localStorage.getItem("username");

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

                <button className="logout-btn">
                    Logout
                </button>

            </div>

        </header>

    );

}

export default Navbar;