import Navigation from "./Navigation";

function AppHeader() {
  return (
    <header>
      <div className="row">
        <span className="brand">Wissens<span>Quiz</span></span>
        <span className="spacer"></span>
        <Navigation />
      </div>
    </header>
  );
}

export default AppHeader;
