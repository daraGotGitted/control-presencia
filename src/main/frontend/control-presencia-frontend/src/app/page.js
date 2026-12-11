"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";

function UserReq() {
    const [input, setInput] = useState("");
    const [error, setError] = useState("");
    const router = useRouter();

    async function handleRequest() {
        setError("");
        try {
            const res = await fetch("/api/user/lookup", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ nif: input.trim() })
            });

            if (!res.ok) {
                setError("User not found");
                return;
            }

            const text = await res.text();
            sessionStorage.setItem("user", text);
            router.push("/user");
        } catch {
            setError("Request failed");
        }
    }

    return (
        <div className="p-6">
            <input
                value={input}
                placeholder="NIF"
                onChange={(e) => setInput(e.target.value)}
            />
            <button type="button" onClick={handleRequest}>TEST</button>
            {error && <p className="text-red-600 mt-2">{error}</p>}
        </div>
    );
}

export default function Home() {
    return (
        <div>
            <UserReq />
        </div>
    );
}