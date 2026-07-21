import "./Upload.css";

import { useEffect, useMemo, useState, useRef } from "react";

import Uppy from "@uppy/core";
import Dashboard from "@uppy/react/dashboard";
import Tus from "@uppy/tus";

import FormControl from "@mui/material/FormControl";
import InputLabel from "@mui/material/InputLabel";
import Select from "@mui/material/Select";
import MenuItem from "@mui/material/MenuItem";
import Alert from "@mui/material/Alert";
import Typography from "@mui/material/Typography";


import { getAllVolumes } from "../../services/volumeService";

function Upload() {

    const [volumes, setVolumes] = useState([]);

    const [selectedVolume, setSelectedVolume] = useState("");

    const selectedVolumeRef = useRef("");
    useEffect(() => {

        loadVolumes();

    }, []);

    const loadVolumes = async () => {

        try {

            const response = await getAllVolumes();

            setVolumes(response);

        }

        catch (error) {

            console.error(error);

        }

    };
    useEffect(() => {
    loadVolumes();
}, []);

    const uppy = useMemo(() => {

        const instance = new Uppy({

            autoProceed: false,

            restrictions: {

                maxNumberOfFiles: 20

            }

        });

      instance.use(Tus, {
    endpoint: "http://localhost:9090/api/v1/tus",

    chunkSize: 5 * 1024 * 1024,

    retryDelays: [0, 1000, 3000, 5000],

    allowedMetaFields: [
        "filename",
        "volumeId",
        "contentType"
    ],

    headers: {
        Authorization: `Bearer ${localStorage.getItem("accessToken")}`
    }
});

instance.on("file-added", (file) => {

   const username = localStorage.getItem("username");

instance.setFileMeta(file.id, {
    filename: file.name,
    volumeId: selectedVolumeRef.current,
    contentType: file.type,
    username: username
});

});

        return instance;

    }, []);

   useEffect(() => {

    selectedVolumeRef.current = selectedVolume;

    uppy.setMeta({

        volumeId: selectedVolume

    });

}, [selectedVolume, uppy]);

console.log("Volumes =", volumes);
console.log("Selected =", selectedVolume);


    return (

        <div className="upload-page">

            <div className="page-header">

                <h1>Upload Files</h1>

            </div>

            <div className="upload-container">

                <Typography
    variant="subtitle1"
    sx={{
        fontWeight: 600,
        mb: 2
    }}
>
    Destination Volume
</Typography>

<div
    style={{
        display: "flex",
        justifyContent: "center",
        marginBottom: "30px"
    }}
><FormControl
    sx={{
        width: 420,
        mb: 4
    }}
>

    <InputLabel>
        Select Volume
    </InputLabel>

    <Select
        value={selectedVolume || ""}
        label="Select Volume"
        onChange={(e) => setSelectedVolume(e.target.value)}
    >

        {volumes.map((volume) => (

            <MenuItem
                key={volume.id}
                value={volume.id}
            >
                {volume.name}
            </MenuItem>

        ))}

    </Select>

</FormControl>

</div>

<Alert
    severity="info"
    sx={{
        mb: 2,
        display: selectedVolume ? "none" : "flex"
    }}
>
    Please select a destination volume before uploading files.
</Alert>

<div
    style={{
        display: "flex",
        justifyContent: "center",
        pointerEvents: selectedVolume ? "auto" : "none",
        opacity: selectedVolume ? 1 : 0.5
    }}
>

    <Dashboard
        uppy={uppy}
        proudlyDisplayPoweredByUppy={false}
        height={500}
        width="900px"
    />
</div>
        <p>
             Drag & Drop files here or browse files to upload.
        </p>
             

            </div>

        </div>

    );

}

export default Upload;