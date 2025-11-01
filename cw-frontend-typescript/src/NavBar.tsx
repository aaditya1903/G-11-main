import { Link, useNavigate } from "react-router-dom";

interface Module {
  code: string;
  name: string;
}

const NavBar = () => {
  const navigate = useNavigate();

  const handleLogout = () => {
    for (const key of Object.keys(sessionStorage)) {
      sessionStorage.removeItem(key);
    }
    navigate("/login");
  };

   const homeMenu = () => {
    if (sessionStorage.getItem("accountType") === "ADMIN") {
      return (
        <Link to="/admin" className={"home-menu"} style={{ marginRight: "10px" }}>Home</Link>
      );
    } else if (sessionStorage.getItem("accountType") === "PROFESSOR") {
      return (
        <Link to="/professor" className={"home-menu"} style={{ marginRight: "10px" }}>Home</Link>
      );
    } else if (sessionStorage.getItem("accountType") === "STUDENT") {
      return (
        <Link to="/student" className={"home-menu"} style={{ marginRight: "10px" }}>Home</Link>
      );
    }
  }

  return (
    <nav className={"navbar"} style={{ display: "flex", justifyContent: "space-between", alignItems: "center", padding: "10px", backgroundColor: "#f8f9fa" }}>
      <div>
        {homeMenu()}
      </div>
      <div className="navbar-links">
        <Link to="/profile">Profile</Link>
        <button className="logout-button" onClick={handleLogout}>Logout</button>
      </div>
    </nav>
  );
};

export default NavBar;