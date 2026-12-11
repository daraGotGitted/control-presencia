"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";

const DAYS_OF_WEEK = [
    { key: "MONDAY", label: "Monday" },
    { key: "TUESDAY", label: "Tuesday" },
    { key: "WEDNESDAY", label: "Wednesday" },
    { key: "THURSDAY", label: "Thursday" },
    { key: "FRIDAY", label: "Friday" },
    { key: "SATURDAY", label: "Saturday" },
    { key: "SUNDAY", label: "Sunday" }
];

const HOURS = Array.from({ length: 24 }, (_, hour) => hour);

function parseTimeToMinutes(timeStr) {
    if (!timeStr || typeof timeStr !== "string") return null;
    const parts = timeStr.split(":").map(Number);
    const hours = parts[0] || 0;
    const minutes = parts[1] || 0;
    const seconds = parts[2] || 0;
    return hours * 60 + minutes + seconds / 60;
}

function formatShortTime(timeStr) {
    if (!timeStr) return "";
    return timeStr.slice(0, 5);
}

function getDayRanges(shift) {
    if (!shift) return [];

    if (Array.isArray(shift)) {
        return shift.filter(range => range?.start && range?.end);
    }

    const ranges = [];
    if (shift.start && shift.end) {
        ranges.push({ start: shift.start, end: shift.end });
    }
    if (shift.start2 && shift.end2) {
        ranges.push({ start: shift.start2, end: shift.end2 });
    }
    return ranges;
}

function isRangeCoveringHour(range, hour) {
    const startMin = parseTimeToMinutes(range?.start);
    const endMin = parseTimeToMinutes(range?.end);
    const slotStartMin = hour * 60;
    const slotEndMin = (hour + 1) * 60;

    if (startMin === null || endMin === null) return false;

    if (endMin > startMin) {
        return slotStartMin < endMin && slotEndMin > startMin;
    }

    if (endMin < startMin) {
        return slotStartMin < endMin || slotEndMin > startMin;
    }

    return false;
}

export default function Home() {
    const [schedule, setSchedule] = useState({});
    const [userNif, setUserNif] = useState("");
    const [userName, setUserName] = useState("");
    const router = useRouter();

    useEffect(() => {
        const storedNif = sessionStorage.getItem("usernif");

        if (!storedNif) {
            router.replace("/");
            return;
        }

        setUserNif(storedNif);

        fetch("api/user/schedule", {
            method: "post",
            headers: {
                "Content-type": "application/json"
            },
            body: JSON.stringify({ nif: storedNif })
        })
            .then(res => res.json())
            .then(data => {
                console.log(data)
                setSchedule(data || {})});

        fetch("api/user/lookup", {
            method: "post",
            headers: {
                "Content-type": "application/json"
            },
            body: JSON.stringify({ nif: storedNif })
        })
            .then(res => res.json())
            .then(data => setUserName(data.name || ""));
    }, [router]);

    const getMatchingRanges = (dayKey, hour) => {
        const ranges = getDayRanges(schedule?.[dayKey]);
        return ranges.filter(range => isRangeCoveringHour(range, hour));
    };

    return (
        <div className="p-6">
            <div className="mb-4 flex items-center justify-between">
                <h1 className="text-xl font-bold">Weekly Schedule — {userName || userNif}</h1>
                <div className="flex items-center gap-4 text-sm">
                    <span className="flex items-center gap-2">
                        <span className="inline-block h-4 w-4 rounded bg-blue-500"></span>
                        Working hours
                    </span>
                    <span className="flex items-center gap-2">
                        <span className="inline-block h-4 w-4 rounded border bg-gray-50"></span>
                        Off hours
                    </span>
                </div>
            </div>

            <div className="overflow-x-auto">
                <table className="w-full border-collapse text-sm">
                    <thead>
                    <tr>
                        <th className="border p-2 text-left bg-gray-100 w-20">Time</th>
                        {DAYS_OF_WEEK.map(day => {
                            const ranges = getDayRanges(schedule?.[day.key]);
                            return (
                                <th key={day.key} className="border p-2 text-center bg-gray-100">
                                    <div>{day.label}</div>
                                    <div className="text-xs font-normal text-gray-600">
                                        {ranges.length > 0
                                            ? ranges
                                                .map(r => `${formatShortTime(r.start)} - ${formatShortTime(r.end)}`)
                                                .join(" / ")
                                            : "Day off"}
                                    </div>
                                </th>
                            );
                        })}
                    </tr>
                    </thead>
                    <tbody>
                    {HOURS.map(hour => {
                        const hourLabel = `${String(hour).padStart(2, "0")}:00`;
                        return (
                            <tr key={hour}>
                                <td className="border px-2 py-1 text-xs text-gray-500 bg-gray-50">
                                    {hourLabel}
                                </td>
                                {DAYS_OF_WEEK.map(day => {
                                    const matchingRanges = getMatchingRanges(day.key, hour);
                                    const working = matchingRanges.length > 0;
                                    const formattedRanges = matchingRanges
                                        .map(r => `${formatShortTime(r.start)} - ${formatShortTime(r.end)}`)
                                        .join(", ");

                                    return (
                                        <td
                                            key={`${day.key}-${hour}`}
                                            className={`border h-6 transition-colors ${
                                                working ? "bg-blue-500/80" : "bg-white"
                                            }`}
                                            title={
                                                working
                                                    ? `${day.label} ${hourLabel}: Working (${formattedRanges})`
                                                    : `${day.label} ${hourLabel}: Off`
                                            }
                                        />
                                    );
                                })}
                            </tr>
                        );
                    })}
                    </tbody>
                </table>
            </div>
        </div>
    );
}