"use client";

import { useState } from "react";

function NewSchedule({ name, surname, nif, type }) {
    const days = ["Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"];
    const [isSplitMode, setIsSplitMode] = useState(false);

    const [horas, setHoras] = useState(
        days.map(() => ({
            start: "",
            end: "",
            start2: "",
            end2: ""
        }))
    );

    const handleChange = (index, field, value) => {
        setHoras((prev) =>
            prev.map((rango, i) =>
                i === index ? { ...rango, [field]: value } : rango
            )
        );
    };

    const formatTime = (time) => {
        if (!time) return null;
        return time.length === 5 ? `${time}:00` : time;
    };

    const handleSubmit = () => {
        const scheduleJson = days.reduce((acc, day, index) => {
            const firstStart = formatTime(horas[index].start);
            const firstEnd = formatTime(horas[index].end);
            const hasFirst = Boolean(firstStart && firstEnd);

            if (!isSplitMode) {
                if (hasFirst) {
                    acc[day.toUpperCase()] = { start: firstStart, end: firstEnd };
                }
                return acc;
            }

            const secondStart = formatTime(horas[index].start2);
            const secondEnd = formatTime(horas[index].end2);
            const hasSecond = Boolean(secondStart && secondEnd);

            if (hasFirst && hasSecond) {
                acc[day.toUpperCase()] = {
                    start: firstStart,
                    end: firstEnd,
                    start2: secondStart,
                    end2: secondEnd
                };
            } else if (hasFirst) {
                acc[day.toUpperCase()] = {
                    start: firstStart,
                    end: firstEnd
                };
            } else if (hasSecond) {
                acc[day.toUpperCase()] = {
                    start: secondStart,
                    end: secondEnd
                };
            }

            return acc;
        }, {});

        const jsonString = JSON.stringify(scheduleJson, null, 2);
        fetch("/api/schedule", {
            method: "post",
            headers: {
                "Content-type": "application/json"
            },
            body: jsonString
        }).then((r) =>
            r.text().then((t) => {
                let id = Number(t);
                if (id === -1) return;
                fetch("/api/user", {
                    method: "post",
                    headers: {
                        "Content-type": "application/json"
                    },
                    body: JSON.stringify({
                        name: name,
                        surname: surname,
                        nif: nif,
                        type: type,
                        schedule: id
                    })
                });
            })
        );
    };

    return (
        <div>
            <button
                type="button"
                onClick={() => setIsSplitMode((prev) => !prev)}
            >
                Mode: {isSplitMode ? "Split shift" : "Continuous shift"}
            </button>

            {horas.map((rango, index) => (
                <div key={days[index]}>
                    <h1>{days[index]}</h1>
                    <div>
                        <input
                            type="time"
                            value={rango.start}
                            onChange={(e) => handleChange(index, "start", e.target.value)}
                        />
                        <input
                            type="time"
                            value={rango.end}
                            onChange={(e) => handleChange(index, "end", e.target.value)}
                        />
                    </div>

                    {isSplitMode && (
                        <div>
                            <input
                                type="time"
                                value={rango.start2}
                                onChange={(e) => handleChange(index, "start2", e.target.value)}
                            />
                            <input
                                type="time"
                                value={rango.end2}
                                onChange={(e) => handleChange(index, "end2", e.target.value)}
                            />
                        </div>
                    )}
                </div>
            ))}
            <button type="button" onClick={handleSubmit}>SUBMIT</button>
        </div>
    );
}

function NewUser() {
    const [name, setName] = useState("");
    const [surname, setSurname] = useState("");
    const [nif, setNif] = useState("");
    const [type, setType] = useState("");

    return (
        <div>
            <input placeholder="Name" onChange={(e) => setName(e.target.value)} />
            <input placeholder="Surname" onChange={(e) => setSurname(e.target.value)} />
            <input placeholder="NIF" onChange={(e) => setNif(e.target.value)} />
            <input placeholder="Type" onChange={(e) => setType(e.target.value)} />
            <NewSchedule
                name={name}
                surname={surname}
                nif={nif}
                type={type}
            />
        </div>
    );
}

export default function Home() {
    return (
        <div>
            <NewUser />
        </div>
    );
}