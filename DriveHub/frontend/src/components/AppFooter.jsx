function AppFooter() {
  const year = new Date().getFullYear();

  return (
    <footer>
      <div className="row">
        <span className="muted">Modul 223</span>
        <span className="spacer"></span>
        <span className="muted">{year}</span>
      </div>
    </footer>
  );
}

export default AppFooter;
