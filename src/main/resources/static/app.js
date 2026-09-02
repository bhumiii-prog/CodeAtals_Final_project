console.log("CodeAtlas frontend loaded!");

async function testBackend() {

    try {

        const response = await fetch("/api/hello");

        const message = await response.json();

        document.getElementById("backendMessage").textContent = message;

    } catch (error) {

        document.getElementById("backendMessage").textContent =
            "Backend connection failed!";

        console.error(error);
    }
}

testBackend();