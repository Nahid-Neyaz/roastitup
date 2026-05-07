import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Home from './pages/Home';
import ConfessionalForm from './pages/ConfessionalForm';
import RoastResult from './pages/RoastResult';
import Callback from './pages/Callback';

function App() {
    return (
        <Router>
            <div className="app-background">
                <Routes>
                    <Route path="/" element={<Home />} />
                    <Route path="/manual" element={<ConfessionalForm />} />
                    <Route path="/callback" element={<Callback />} />

                    {/* Updated path to match navigate("/roast-me") in Callback.jsx */}
                    <Route path="/roast-me" element={<RoastResult />} />

                    {/* Keep your permalink route as is */}
                    <Route path="/r/:roastId" element={<RoastResult isPermalink={true} />} />
                </Routes>
            </div>
        </Router>
    );
}

export default App;