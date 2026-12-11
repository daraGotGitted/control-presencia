"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";

export default function Home() {
    const [records, setRecords] = useState([]);
    const [schedule, setSchedule] = useState({});
    const [userNif, setUserNif] = useState("");
    const router = useRouter();

    useEffect(() => {
        const storedNif = sessionStorage.getItem("usernif");

        if (!storedNif) {
            router.replace("/");
            return;
        }

        setUserNif(storedNif);

        fetch("/api/user/schedule", {
            method: "post",
            headers: {
                "Content-type": "application/json"
            },
            body: JSON.stringify({ nif: storedNif })
        })
            .then(res => res.ok ? res.json() : {})
            .then(data => setSchedule(data || {}))
            .catch(() => setSchedule({}));

        fetch("/api/record", {
            method: "post",
            headers: {
                "Content-type": "application/json"
            },
            body: JSON.stringify({ nif: storedNif })
        })
            .then(res => res.ok ? res.json() : [])
            .then(data => setRecords(Array.isArray(data) ? data : []))
            .catch(() => setRecords([]));
    }, [router]);

    const toDateObj = (epoch) => {
        if (!epoch) return null;
        const timestamp = epoch.toString().length <= 10 ? epoch * 1000 : epoch;
        return new Date(timestamp);
    };

    const toLocalDateKey = (dateObj) => {
        const year = dateObj.getFullYear();
        const month = String(dateObj.getMonth() + 1).padStart(2, "0");
        const day = String(dateObj.getDate()).padStart(2, "0");
        return `${year}-${month}-${day}`;
    };

    const formatEpochTime = (epoch) => {
        const dateObj = toDateObj(epoch);
        if (!dateObj) return "-";

        return dateObj.toLocaleTimeString("en-GB", {
            hour: "2-digit",
            minute: "2-digit",
            second: "2-digit",
            hour12: false
        });
    };

    const formatDuration = (totalMs) => {
        const safeMs = Math.max(0, totalMs || 0);
        const totalSeconds = Math.floor(safeMs / 1000);
        const hours = Math.floor(totalSeconds / 3600);
        const minutes = Math.floor((totalSeconds % 3600) / 60);
        const seconds = totalSeconds % 60;
        const pad = (n) => n.toString().padStart(2, "0");
        return `${pad(hours)}:${pad(minutes)}:${pad(seconds)}`;
    };

    const getDayKeyFromDate = (dateObj) => {
        const days = ["SUNDAY", "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY"];
        return days[dateObj.getDay()];
    };

    const getDelayInfo = (dateObj, dayKey, recordType) => {
        if (recordType === "OUT") {
            return { text: "Clock out", isOverTenMinutes: false };
        }

        const startStr = schedule?.[dayKey]?.start;
        if (!startStr) {
            return { text: "No schedule", isOverTenMinutes: false };
        }

        const parts = startStr.split(":").map(Number);
        const scheduledDate = new Date(dateObj);
        scheduledDate.setHours(parts[0] || 0, parts[1] || 0, parts[2] || 0, 0);

        const diffMs = dateObj.getTime() - scheduledDate.getTime();

        if (diffMs <= 0) {
            return { text: "On time", isOverTenMinutes: false };
        }

        return {
            text: `+${formatDuration(diffMs)}`,
            isOverTenMinutes: diffMs > 10 * 60 * 1000
        };
    };

    const calculateDayWorkedMs = (dayRecords) => {
        if (!Array.isArray(dayRecords) || dayRecords.length < 2) return 0;

        const sorted = [...dayRecords]
            .map(r => ({
                dateObj: toDateObj(r.epoch),
                type: (r.type || "").toUpperCase()
            }))
            .filter(item => item.dateObj)
            .sort((a, b) => a.dateObj.getTime() - b.dateObj.getTime());

        const hasExplicitTypes = sorted.some(item => item.type === "IN" || item.type === "OUT");

        if (!hasExplicitTypes) {
            let workedMs = 0;
            for (let i = 0; i + 1 < sorted.length; i += 2) {
                workedMs += Math.max(0, sorted[i + 1].dateObj.getTime() - sorted[i].dateObj.getTime());
            }
            return workedMs;
        }

        let workedMs = 0;
        let openInTime = null;

        for (const item of sorted) {
            if (item.type === "IN") {
                if (openInTime === null) {
                    openInTime = item.dateObj.getTime();
                }
            } else if (item.type === "OUT") {
                if (openInTime !== null) {
                    workedMs += Math.max(0, item.dateObj.getTime() - openInTime);
                    openInTime = null;
                }
            }
        }

        return workedMs;
    };

    const buildAttendanceData = () => {
        if (!Array.isArray(records) || records.length === 0) {
            return { rows: [], totalWorkedMs: 0 };
        }

        const recordsByDate = new Map();
        let minDate = null;

        for (const item of records) {
            const dateObj = toDateObj(item.epoch);
            if (!dateObj) continue;

            const normalizedDay = new Date(dateObj.getFullYear(), dateObj.getMonth(), dateObj.getDate());
            if (!minDate || normalizedDay < minDate) {
                minDate = normalizedDay;
            }

            const key = toLocalDateKey(normalizedDay);
            if (!recordsByDate.has(key)) {
                recordsByDate.set(key, []);
            }
            recordsByDate.get(key).push(item);
        }

        if (!minDate) return { rows: [], totalWorkedMs: 0 };

        const now = new Date();
        const today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
        const defaultName = records[0]?.name || "-";
        const defaultNif = records[0]?.nif || userNif;

        const rows = [];
        let totalWorkedMs = 0;
        const cursor = new Date(minDate);

        while (cursor <= today) {
            const dateKey = toLocalDateKey(cursor);
            const dayKey = getDayKeyFromDate(cursor);
            const hasScheduledShift = Boolean(schedule?.[dayKey]);
            const dayRecords = recordsByDate.get(dateKey) || [];

            if (dayRecords.length > 0) {
                dayRecords.sort((a, b) => a.epoch - b.epoch);
                const dayWorkedMs = calculateDayWorkedMs(dayRecords);
                totalWorkedMs += dayWorkedMs;

                for (let i = 0; i < dayRecords.length; i++) {
                    const item = dayRecords[i];
                    const dateObj = toDateObj(item.epoch);
                    const recordType = (item.type || (i % 2 === 0 ? "IN" : "OUT")).toUpperCase();
                    const delay = getDelayInfo(dateObj, dayKey, recordType);
                    rows.push({
                        nif: item.nif,
                        name: item.name,
                        type: recordType,
                        time: formatEpochTime(item.epoch),
                        day: item.day || dayKey,
                        date: item.date || dateKey,
                        attended: true,
                        delayText: delay.text,
                        isAlert: delay.isOverTenMinutes,
                        workedText: i === 0 && dayWorkedMs > 0 ? formatDuration(dayWorkedMs) : "-"
                    });
                }
            } else if (hasScheduledShift) {
                rows.push({
                    nif: defaultNif,
                    name: defaultName,
                    type: "-",
                    time: "-",
                    day: dayKey,
                    date: dateKey,
                    attended: false,
                    delayText: "Absent",
                    isAlert: true,
                    workedText: "-"
                });
            }

            cursor.setDate(cursor.getDate() + 1);
        }

        return { rows, totalWorkedMs };
    };

    const { rows, totalWorkedMs } = buildAttendanceData();

    const summary = rows.reduce(
        (acc, row) => {
            if (!row.attended) {
                acc.absent += 1;
            } else if (row.type === "OUT") {
                return acc;
            } else if (row.isAlert) {
                acc.delayed += 1;
            } else {
                acc.onTime += 1;
            }
            return acc;
        },
        { onTime: 0, delayed: 0, absent: 0 }
    );

    return (
        <div className="p-6">
            <div className="flex gap-4 mb-6">
                <div className="border rounded p-4">
                    <p className="text-sm text-gray-500">On time</p>
                    <p className="text-2xl font-bold text-green-600">{summary.onTime}</p>
                </div>
                <div className="border rounded p-4">
                    <p className="text-sm text-gray-500">Delayed</p>
                    <p className="text-2xl font-bold text-amber-600">{summary.delayed}</p>
                </div>
                <div className="border rounded p-4">
                    <p className="text-sm text-gray-500">Absent</p>
                    <p className="text-2xl font-bold text-red-600">{summary.absent}</p>
                </div>
                <div className="border rounded p-4">
                    <p className="text-sm text-gray-500">Worked hours</p>
                    <p className="text-2xl font-bold text-blue-600">{formatDuration(totalWorkedMs)}</p>
                </div>
            </div>

            <table>
                <thead>
                <tr>
                    <th className="px-4">NIF</th>
                    <th className="px-4">Name</th>
                    <th className="px-4">Type</th>
                    <th className="px-4">Time</th>
                    <th className="px-4">Day</th>
                    <th className="px-4">Date</th>
                    <th className="px-4">Status / Delay</th>
                    <th className="px-4">Worked</th>
                </tr>
                </thead>
                <tbody>
                {rows.map((row, index) => (
                    <tr key={index} className={!row.attended ? "bg-red-50" : ""}>
                        <td className="px-4">{row.nif}</td>
                        <td className="px-4">{row.name}</td>
                        <td className="px-4">{row.type}</td>
                        <td className="px-4">{row.time}</td>
                        <td className="px-4">{row.day}</td>
                        <td className="px-4">{row.date}</td>
                        <td className={`px-4 ${row.isAlert ? "text-red-600 font-semibold" : ""}`}>
                            {row.delayText}
                        </td>
                        <td className="px-4">{row.workedText}</td>
                    </tr>
                ))}
                </tbody>
            </table>
        </div>
    );
}