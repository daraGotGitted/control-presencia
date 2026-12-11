"use client"

import {useState} from "react";

function NewSchedule({name, surname, nif, type}) {
    const [horas, setHoras] = useState(["", "", "", "", "", "", ""]);
    const days = ["Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"]

    const handleChange = (index, value) => {
        setHoras((prev) =>
            prev.map((hora, i) => (i === index ? value : hora))
        );
    };

    const handleSubmit = () => {

    }

    return (
        <div>
            {horas.map((hora, index) => (
                <div>
                    <h1>{days[index]}</h1>
                    <input
                        key={index}
                        type="time"
                        value={hora}
                        onChange={(e) => handleChange(index, e.target.value)}
                    />

                </div>
            ))}
            <button onClick={handleSubmit}>SUBMIT</button>
        </div>
    );
}

function NewUser() {
    const [name, setName] = useState("")
    const [surname, setSurname] = useState("")
    const [nif, setNif] = useState("")
    const [type, setType] = useState("")

    return (
        <div>
            <input placeholder="Name" onChange={e => setName(e.target.value)}></input>
            <input placeholder="Surname" onChange={e => setSurname(e.target.value)}></input>
            <input placeholder="NIF" onChange={e => setNif(e.target.value)}></input>
            <input placeholder="Type" onChange={e => setType(e.target.value)}></input>
            <NewSchedule
                name={name}
                surname={surname}
                nif={nif}
                type={type}
            >


            </NewSchedule>
        </div>
    )
}

export default function Home() {
    return (
        <div>
            <NewUser></NewUser>
        </div>
    )
}