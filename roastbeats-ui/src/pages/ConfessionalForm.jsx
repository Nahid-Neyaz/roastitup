import { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';

export default function ConfessionalForm() {
    const [username, setUsername] = useState('');
    const [musicTaste, setMusicTaste] = useState('');
    const navigate = useNavigate();

    const handleSubmit = (e) => {
        e.preventDefault();
        navigate('/roast', {
            state: { source: 'manual', username, musicTaste }
        });
    };

    return (
        <div className="glass-card">
            <h2>Manual Mode</h2>
            <p className="manual-description">No Spotify? No problem. Tell us what you listen to.</p>

            <form onSubmit={handleSubmit} className="input-group">
                <label htmlFor="username" className="input-label">Your Name</label>
                <input
                    type="text"
                    id="username"
                    className="glass-input"
                    placeholder="Type your name here"
                    value={username}
                    onChange={(e) => setUsername(e.target.value)}
                    required
                />

                <label htmlFor="music_taste" className="input-label">Describe your taste</label>
                <textarea
                    id="music_taste"
                    className="glass-input glass-textarea"
                    rows="5"
                    placeholder="e.g. I mainly listen to Taylor Swift, Drake..."
                    value={musicTaste}
                    onChange={(e) => setMusicTaste(e.target.value)}
                    required
                />

                <div className="form-actions">
                    <button type="submit" className="btn-spotify">
                        Roast Me
                    </button>
                    <Link to="/" className="btn-secondary">Back</Link>
                </div>
            </form>
        </div>
    );
}