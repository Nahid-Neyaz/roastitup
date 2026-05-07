import { useEffect, useRef } from "react";
import { useNavigate, useLocation } from "react-router-dom";
import axios from "axios";

const Callback = () => {
    const location = useLocation();
    const navigate = useNavigate();
    // 1. Create a reference to track if we already sent the code
    const hasFetched = useRef(false);

    useEffect(() => {
        const urlParams = new URLSearchParams(location.search);
        const code = urlParams.get("code");

        // 2. Only run the axios call if we have a code AND we haven't fetched yet
        if (code && !hasFetched.current) {
            hasFetched.current = true; // 3. Immediately lock it so the second render ignores this block

            // Send the code to your Spring Boot backend
            axios.post("http://127.0.0.1:8080/api/spotify/callback", { code })
                .then(res => {
                    const token = res.data.accessToken;
                    localStorage.setItem("spotify_token", token);
                    navigate("/roast-me"); // Take user to the roast page
                })
                .catch(err => console.error("Login failed", err));
        }
    }, [location, navigate]);

    return <div>Connecting to Spotify... Prepare to be roasted.</div>;
};

export default Callback;