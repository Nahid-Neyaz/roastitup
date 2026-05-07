import { useState, useEffect, useRef } from 'react';
import { useLocation, useParams, Link, useNavigate } from 'react-router-dom';
import html2canvas from 'html2canvas';

const LOADING_MESSAGES = [
    "Judging your life choices...",
    "Asking AI why you listen to this...",
    "Analyzing cringe levels...",
    "Generating insults...",
    "Trying not to laugh..."
];

export default function RoastResult({ isPermalink = false }) {
    const location = useLocation();
    const navigate = useNavigate();
    const { roastId } = useParams();
    const cardRef = useRef(null);

    const [isLoading, setIsLoading] = useState(true);
    const [msgIndex, setMsgIndex] = useState(0);
    const [roastData, setRoastData] = useState(null);
    const [showModal, setShowModal] = useState(false);
    const [previewImage, setPreviewImage] = useState(null);

    // Rotate loading text
    useEffect(() => {
        if (!isLoading) return;
        const interval = setInterval(() => {
            setMsgIndex((prev) => (prev + 1) % LOADING_MESSAGES.length);
        }, 1500);
        return () => clearInterval(interval);
    }, [isLoading]);

    // REAL FETCH LOGIC
    useEffect(() => {
        const getRoast = async () => {
            try {
                let response;

                if (isPermalink && roastId) {
                    // Method A: Fetch an existing roast by ID (for shared links)
                    response = await fetch(`http://127.0.0.1:8080/api/v1/roasts/${roastId}`);
                } else if (location.state) {
                    // Method B: Generate a BRAND NEW roast (from manual form)
                    response = await fetch("http://127.0.0.1:8080/api/v1/roast/generate", {
                        method: "POST",
                        headers: { "Content-Type": "application/json" },
                        body: JSON.stringify({
                            username: location.state.username,
                            musicTaste: location.state.musicTaste,
                            source: location.state.source || 'manual'
                        }),
                    });
                } else if (localStorage.getItem("spotify_token")) {
                    // Method C: Spotify Login! Found the token in storage.
                    const token = localStorage.getItem("spotify_token");

                    // Send the token to the Spring Boot backend
                    response = await fetch("http://127.0.0.1:8080/api/v1/roast/spotify", {
                        method: "POST",
                        headers: { "Content-Type": "application/json" },
                        body: JSON.stringify({ accessToken: token }),
                    });

                    // Remove the token so a page refresh doesn't cause an error loop
                    localStorage.removeItem("spotify_token");

                } else {
                    // No data, no ID, and no token? Send them home.
                    navigate('/');
                    return;
                }

                if (!response.ok) throw new Error("Server error");
                const data = await response.json();
                setRoastData(data);
            } catch (err) {
                console.error("Fetch failed:", err);
                setRoastData({
                    username: "Oops!",
                    headline: "Connection Failed",
                    roastBody: "The AI is giving us the silent treatment. Make sure your Spring Boot backend is running on port 8080 and has the correct endpoints!",
                    score: 0,
                    datingLife: "Single and offline"
                });
            } finally {
                setIsLoading(false);
            }
        };

        getRoast();
    }, [isPermalink, roastId, location.state, navigate]);

    // Handle HTML2Canvas Sharing
    const handleShareClick = async () => {
        setShowModal(true);
        setPreviewImage(null);

        if (cardRef.current) {
            const clone = cardRef.current.cloneNode(true);
            clone.classList.add('capture-mode');

            // Remove buttons from the share image
            const actions = clone.querySelector('.form-actions');
            if (actions) actions.remove();

            clone.style.position = 'absolute';
            clone.style.left = '-9999px';
            document.body.appendChild(clone);

            try {
                const canvas = await html2canvas(clone, {
                    scale: 2,
                    useCORS: true,
                    backgroundColor: '#121212'
                });
                setPreviewImage(canvas.toDataURL("image/png"));
            } catch (err) {
                console.error("Screenshot failed", err);
            } finally {
                document.body.removeChild(clone);
            }
        }
    };

    const downloadImage = () => {
        if (!previewImage) return;
        const link = document.createElement('a');
        link.download = `RoastBeats_${roastData?.username || 'Roast'}.png`;
        link.href = previewImage;
        link.click();
    };

    if (isLoading) {
        return (
            <div id="loading-container">
                <div className="vinyl-wrapper"><div className="vinyl-record"></div></div>
                <h3 className="loading-msg">{LOADING_MESSAGES[msgIndex]}</h3>
            </div>
        );
    }

    if (!roastData) return <div className="glass-card">Failed to load roast.</div>;

    return (
        <>
            <div ref={cardRef} className="glass-card result-container fade-in">
                <div className="header-container">
                    <img
                        src={roastData.profileImageUrl || `https://ui-avatars.com/api/?name=${roastData.username}`}
                        alt="Profile"
                        className="profile-img"
                    />
                    <h1 className="username-title">{roastData.username}</h1>
                </div>

                <div className="headline">"{roastData.headline}"</div>
                <div className="roast-text" dangerouslySetInnerHTML={{ __html: roastData.roastBody }}></div>

                <div className="stats-grid">
                    <div className="stat-card">
                        <div className="score-label">Taste Score</div>
                        <div className="score-value">{roastData.score}</div>
                    </div>
                    <div className="stat-card">
                        <div className="dating-label">Dating Vibe</div>
                        <div className="dating-text">{roastData.datingLife}</div>
                    </div>
                </div>

                <div className="form-actions">
                    <Link to="/" className="btn-secondary">Roast Again</Link>
                    <button onClick={handleShareClick} className="btn-spotify">
                        Share Result
                    </button>
                </div>

                <div className="capture-footer">RoastBeats</div>
            </div>

            {showModal && (
                <div className="share-modal-overlay">
                    <div className="share-modal">
                        <h3 className="share-title">Share Your Shame</h3>
                        <div id="preview-container">
                            {!previewImage ? (
                                <div className="loading-spinner">Generating Preview...</div>
                            ) : (
                                <img src={previewImage} alt="Roast Preview" style={{ width: '100%', borderRadius: '10px' }} />
                            )}
                        </div>
                        <div className="share-grid">
                            <button onClick={downloadImage} className="social-btn download" disabled={!previewImage}>
                                Save to Device
                            </button>
                        </div>
                        <button onClick={() => setShowModal(false)} className="close-modal-btn">Close</button>
                    </div>
                </div>
            )}
        </>
    );
}