"use client"
import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";

function TurnManagement({user}) {
    useEffect(() => {

    }, [])

    function handleInput() {
        fetch("api/register", {
            method: "post",
            headers: {
                "Content-type":"application/json"
            },
            body: JSON.stringify(user)
        })
    }

    return (
        <div>
            <button onClick={handleInput}>Register turn</button>
        </div>
    )
}

export default function Home() {
    const [userData, setUserData] = useState({})
    const router = useRouter();

    useEffect(() => {
        const data = sessionStorage.getItem("user");

        if (!data) {
            router.replace("/");
            return;
        }

        setUserData(JSON.parse(data))
    }, [router]);

    return (
        <div>
            <h1>Bienvenido {userData.name}</h1>
            <TurnManagement user={userData}></TurnManagement>
        </div>
    )
}