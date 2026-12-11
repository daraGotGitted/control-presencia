"use client";

import { useEffect, useState, useCallback } from "react";
import { useRouter } from "next/navigation";

function toLocalDateKey(dateObj) {
    const year = dateObj.getFullYear();
    const month = String(dateObj.getMonth() + 1).padStart(2, "0");
    const day = String(dateObj.getDate()).padStart(2, "0");
    return `${year}-${month}-${day}`;
}

function toDateObj(epoch) {
    if (!epoch) return null;
    const timestamp = epoch.toString().length <= 10 ? epoch * 1000 : epoch;
    return new Date(timestamp);
}

function TurnManagement({ user }) {
    const [lastTypeToday, setLastTypeToday] = useState(null);
    const [loadingStatus, setLoadingStatus] = useState(false);
    const [statusMessage, setStatusMessage] = useState("");
    const [isError, setIsError] = useState(false);
    const [submitting, setSubmitting] = useState(false);

    const refreshTodayStatus = useCallback(async (nif) => {
        if (!nif) return;
        setLoadingStatus(true);
        try {
            const res = await fetch("/api/record", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ nif })
            });

            if (!res.ok) {
                setLastTypeToday(null);
                return;
            }

            const data = await res.json();
            if (!Array.isArray(data)) {
                setLastTypeToday(null);
                return;
            }

            const todayKey = toLocalDateKey(new Date());
            const todayRecords = data
                .filter((item) => {
                    if (item.date === todayKey) return true;
                    const d = toDateObj(item.epoch);
                    return d ? toLocalDateKey(d) === todayKey : false;
                })
                .sort((a, b) => Number(a.epoch) - Number(b.epoch));

            if (todayRecords.length === 0) {
                setLastTypeToday(null);
                return;
            }

            const latest = todayRecords[todayRecords.length - 1];
            const inferredType =
                latest.type && latest.type.trim()
                    ? latest.type.trim().toUpperCase()
                    : todayRecords.length % 2 === 1
                        ? "IN"
                        : "OUT";

            setLastTypeToday(inferredType);
        } catch {
            // Keep current status on transient network error
        } finally {
            setLoadingStatus(false);
        }
    }, []);

    useEffect(() => {
        if (user?.nif) {
            refreshTodayStatus(user.nif);
        }
    }, [user?.nif, refreshTodayStatus]);

    const isClockedIn = lastTypeToday === "IN";
    const clockInDisabled = submitting || loadingStatus || isClockedIn;
    const clockOutDisabled = submitting || loadingStatus || !isClockedIn;

    async function handleTurnAction(turnType) {
        if (!user?.nif || submitting) return;
        if (turnType === "IN" && clockInDisabled) return;
        if (turnType === "OUT" && clockOutDisabled) return;

        setSubmitting(true);
        setStatusMessage("");
        setIsError(false);

        try {
            const res = await fetch("/api/register", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    ...user,
                    type: turnType
                })
            });

            const text = await res.text();
            if (!res.ok) {
                setIsError(true);
                setStatusMessage(text || "Could not register turn");
                await refreshTodayStatus(user.nif);
                return;
            }

            setLastTypeToday(turnType);
            setIsError(false);
            await refreshTodayStatus(user.nif);
        } catch {
            setIsError(true);
            setStatusMessage("Network error while registering turn");
        } finally {
            setSubmitting(false);
        }
    }

    return (
        <div className="my-4">
            <p className="text-sm text-gray-600 mb-2">
                Current status:{" "}
                <span className="font-semibold">
                    {loadingStatus
                        ? "Checking..."
                        : isClockedIn
                            ? "Clocked in"
                            : "Clocked out"}
                </span>
            </p>
            <div className="flex gap-3">
                <button
                    type="button"
                    disabled={clockInDisabled}
                    onClick={() => handleTurnAction("IN")}
                    className="disabled:opacity-40 disabled:cursor-not-allowed"
                >
                    Clock in
                </button>
                <button
                    type="button"
                    disabled={clockOutDisabled}
                    onClick={() => handleTurnAction("OUT")}
                    className="disabled:opacity-40 disabled:cursor-not-allowed"
                >
                    Clock out
                </button>
            </div>
            {statusMessage && (
                <p className={isError ? "text-red-600 mt-2" : "text-green-600 mt-2"}>
                    {statusMessage}
                </p>
            )}
        </div>
    );
}

export default function Home() {
    const [userData, setUserData] = useState({});
    const router = useRouter();

    useEffect(() => {
        const data = sessionStorage.getItem("user");

        if (!data) {
            router.replace("/");
            return;
        }

        try {
            setUserData(JSON.parse(data));
        } catch {
            router.replace("/");
        }
    }, [router]);

    function handleRecord() {
        if (!userData?.nif) return;
        sessionStorage.setItem("usernif", userData.nif);
        router.push("/record");
    }

    function handleSchedule() {
        if (!userData?.nif) return;
        sessionStorage.setItem("usernif", userData.nif);
        router.push("/schedule");
    }

    return (
        <div className="p-6">
            <h1 className="text-xl font-bold">Welcome {userData.name}</h1>
            <TurnManagement user={userData} />
            <div className="flex gap-3 mt-4">
                <button type="button" onClick={handleRecord}>Record</button>
                <button type="button" onClick={handleSchedule}>Schedule</button>
            </div>
        </div>
    );
}