import Navigation from "./Navigation";

function AppHeader() {
  return (
    <header>
      <div className="row">
        <span className="brand">Drive<span>Hub</span></span>
        <span className="spacer"></span>
        <Navigation />
      </div>
    </header>
  );
}

export default AppHeader;
