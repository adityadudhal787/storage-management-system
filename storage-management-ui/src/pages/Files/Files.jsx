import { useEffect, useState } from "react";

import {
    getAllFiles,
    deleteFile,
    downloadFile,
     deleteAllVersions,
    copyFile,
    getVersionHistory,
    getFilesByVolume,
    deleteVersion,
    copyVersion
} from "../../services/fileService";

import { getAllVolumes } from "../../services/volumeService";

import { DataGrid } from "@mui/x-data-grid";

import ContentCopyIcon from "@mui/icons-material/ContentCopy";

import TextField from "@mui/material/TextField";
import Button from "@mui/material/Button";
import IconButton from "@mui/material/IconButton";

import VisibilityIcon from "@mui/icons-material/Visibility";
import DownloadIcon from "@mui/icons-material/Download";
import DeleteIcon from "@mui/icons-material/Delete";

import { toast } from "react-toastify";

import Dialog from "@mui/material/Dialog";
import DialogTitle from "@mui/material/DialogTitle";
import DialogContent from "@mui/material/DialogContent";
import DialogActions from "@mui/material/DialogActions";

import FormControl from "@mui/material/FormControl";
import InputLabel from "@mui/material/InputLabel";
import Select from "@mui/material/Select";
import MenuItem from "@mui/material/MenuItem";
import Typography from "@mui/material/Typography";
import HistoryIcon from "@mui/icons-material/History";

import Box from "@mui/material/Box";
import Chip from "@mui/material/Chip";

import "./Files.css";

import FileDetailsDialog from "../../components/Files/FileDetailsDialog";

function Files() {

    const [files, setFiles] = useState([]);

    const [search, setSearch] = useState("");

    const [selectedFile, setSelectedFile] = useState(null);

    const [viewOpen, setViewOpen] = useState(false);

    const [deleteOpen, setDeleteOpen] = useState(false);

    const [processingId, setProcessingId] = useState(null);

    const [loading, setLoading] = useState(false);

    const [copyOpen, setCopyOpen] = useState(false);

    const [versionOpen, setVersionOpen] = useState(false);

    const [copyVersionOpen, setCopyVersionOpen] = useState(false);

const [selectedCopyVersion, setSelectedCopyVersion] = useState(null);
    
const [versions, setVersions] = useState([]);

const [selectedVersionFile, setSelectedVersionFile] = useState(null);

const [selectedCopyFile, setSelectedCopyFile] = useState(null);

const [targetVolumeId, setTargetVolumeId] = useState("");

const [volumes, setVolumes] = useState([]);


    useEffect(() => {

        loadFiles();

    }, []);

const handleVersionHistory = async (file) => {

    try {

        const response = await getVersionHistory(file.id);

        setVersions(response);

        setSelectedVersionFile(file);

        setVersionOpen(true);

    } catch (error) {

        console.error(error);

        toast.error("Failed to load history.");

    }

};


const handleVersionDownload = async (version) => {

    try {

        const response = await downloadFile(version.id);

        const url = window.URL.createObjectURL(
            new Blob([response.data])
        );

        const link = document.createElement("a");

        link.href = url;

        // Build filename like Google Drive
        const originalName = version.originalFileName;

        const lastDot = originalName.lastIndexOf(".");

        let fileName;

        if (lastDot !== -1) {

            const name = originalName.substring(0, lastDot);

            const extension = originalName.substring(lastDot);

            fileName =
                `${name} (Version ${version.version})${extension}`;

        } else {

            fileName =
                `${originalName} (Version ${version.version})`;

        }

        link.download = fileName;

        document.body.appendChild(link);

        link.click();

        document.body.removeChild(link);

        window.URL.revokeObjectURL(url);

    } catch (error) {

        console.error(error);

        toast.error("Failed to download version.");

    }

};

 const loadFiles = async () => {

    try {

        setLoading(true);

        const response = await getAllFiles();

        setFiles(response);

    }
    catch (error) {

        console.error(error);

    }
    finally {

        setLoading(false);

    }

};


    const handleView = (file) => {

    setSelectedFile(file);

    setViewOpen(true);

};

const handleDeleteConfirm = async () => {

    try {

        await deleteAllVersions(selectedFile.fileGroupId);

        setDeleteOpen(false);

        setSelectedFile(null);

        toast.success("File deleted successfully.");

        loadFiles();

    }

    catch (error) {

        console.error(error);

        toast.error(
            error.response?.data?.message ||
            "Failed to delete file."
        );

    }

};

 const handleDownload = async (file) => {

    try {

        setProcessingId(file.id);

        const response = await downloadFile(file.id);

        const url = window.URL.createObjectURL(new Blob([response.data]));

        const link = document.createElement("a");

        link.href = url;
        link.download = file.originalFileName;

        document.body.appendChild(link);

        link.click();

        document.body.removeChild(link);

        window.URL.revokeObjectURL(url);

        loadFiles();

    } catch (error) {

        console.error(error);

    } finally {

        setProcessingId(null);

    }

};

const handleDeleteVersion = async (version) => {

    try {

        await deleteVersion(version.id);

        toast.success("Version deleted successfully.");

        // Refresh the main file list
        await loadFiles();

        try {

            // Reload files from the same volume
            const refreshedFiles =
                await getFilesByVolume(selectedVersionFile.volumeId);

            // Find the latest version of the same logical file
            const latestFile = refreshedFiles.find(
                file =>
                    file.originalFileName === selectedVersionFile.originalFileName &&
                    file.latest === true
            );

            // No file left -> close dialog
            if (!latestFile) {

                setVersionOpen(false);
                setVersions([]);
                return;

            }

            // Update selected file to the new latest version
            setSelectedVersionFile(latestFile);

            // Load remaining version history
            const response =
                await getVersionHistory(latestFile.id);

            setVersions(response);

        } catch (err) {

            if (err.response?.status === 404) {

                setVersionOpen(false);
                setVersions([]);

            } else {

                throw err;

            }

        }

    } catch (error) {

        console.error(error);

        toast.error(
            error.response?.data?.message ||
            "Failed to delete version."
        );

    }

};

const handleCopyVersionConfirm = async () => {

    try {

        const response = await copyVersion(

            selectedCopyVersion.id,

            targetVolumeId

        );

        toast.success(response.message);

        setCopyOpen(false);

        setSelectedCopyVersion(null);

        setTargetVolumeId("");

        loadFiles();

    } catch (error) {

        console.error(error);

        toast.error(
            error.response?.data?.message ||
            "Version copy failed."
        );

    }

};

const handleCopyVersion = async (version) => {

    try {

        const allVolumes = await getAllVolumes();

        const activeVolumes = allVolumes.filter(
            volume => volume.status === "ACTIVE"
        );

        setVolumes(activeVolumes);

        setSelectedCopyVersion(version);

        setSelectedCopyFile(null);

        setTargetVolumeId("");

        setCopyOpen(true);

    } catch (error) {

        console.error(error);

        toast.error("Failed to load volumes.");

    }

};

const handleCopyClick = async (file) => {

    try {

        const allVolumes = await getAllVolumes();

        const activeVolumes = allVolumes.filter(
            volume =>
                volume.status === "ACTIVE" &&
                volume.name !== file.volumeName
        );

        setVolumes(activeVolumes);

        setSelectedCopyFile(file);

        setSelectedCopyVersion(null);

        setTargetVolumeId("");

        setCopyOpen(true);

    } catch (error) {

        console.error(error);

        toast.error("Failed to load volumes.");

    }

};



const handleCopy = async () => {

    try {

        setProcessingId(copyFile.id);

        const response = await copyFile(

           selectedCopyFile.id,

            targetVolumeId

        );

        setCopyOpen(false);

        setTargetVolumeId("");

       setSelectedCopyFile(null);

        await loadFiles();
toast.success(response.message);

    } catch (error) {

        console.error(error);

       toast.error(
    error.response?.data?.message ||
    "File copy failed."
);

    } finally {

        setProcessingId(null);

    }

};


const handleDeleteClick = (file) => {

    setSelectedFile(file);

    setDeleteOpen(true);

};

    const filteredFiles = files.filter((file) =>

        file.fileName.toLowerCase().includes(search.toLowerCase()) ||

        file.originalFileName.toLowerCase().includes(search.toLowerCase()) ||

        file.volumeName.toLowerCase().includes(search.toLowerCase()) ||

        file.uploadedBy.toLowerCase().includes(search.toLowerCase())

    );

    const columns = [

        {
            field: "fileName",
            headerName: "File Name",
            flex: 1.5
        },

        {
            field: "volumeName",
            headerName: "Volume",
            flex: 1
        },

        {
            field: "uploadedBy",
            headerName: "Uploaded By",
            flex: 1
        },

        {
            field: "fileSize",
            headerName: "Size",
            flex: 1,

            renderCell: (params) => {

                const size = params.value;

                if (size >= 1024 * 1024 * 1024) {

                    return (size / (1024 * 1024 * 1024)).toFixed(2) + " GB";

                }

                if (size >= 1024 * 1024) {

                    return (size / (1024 * 1024)).toFixed(2) + " MB";

                }

                if (size >= 1024) {

                    return (size / 1024).toFixed(2) + " KB";

                }

                return size + " B";

            }

        },

        {
            field: "uploadedAt",
            headerName: "Uploaded",
            flex: 1.3,

            renderCell: (params) =>

                new Date(params.value).toLocaleString()

        },

        {
            field: "downloadCount",
            headerName: "Downloads",
            flex: 0.8
        },

        {
    field: "actions",
    headerName: "Actions",
    sortable: false,
    filterable: false,
    width: 240,

   renderCell: (params) => (

    <>

        <IconButton
            color="primary"
            onClick={() => handleView(params.row)}
            title="View File Details"
        >
            <VisibilityIcon />
        </IconButton>

        <IconButton
            color="success"
             disabled={processingId === params.row.id}
            onClick={() => handleDownload(params.row)}
            title="Download File"
        >
            <DownloadIcon />
        </IconButton>

        <IconButton
    color="info"
    onClick={() => handleVersionHistory(params.row)}
    title="Version History"
>
    <HistoryIcon />
</IconButton>


        <IconButton
    color="secondary"
    disabled={processingId === params.row.id}
    onClick={() => handleCopyClick(params.row)}
    title="Copy File"
>
    <ContentCopyIcon />
</IconButton>

        <IconButton
            color="error"
             disabled={processingId === params.row.id}
            onClick={() => handleDeleteClick(params.row)}
            title="Delete File"
        >
            <DeleteIcon />
        </IconButton>

    </>

)

}

    ];

   return (

    <div className="files-page">

        <div className="page-header">

            <h1>Files</h1>

            <div className="header-actions">

                <TextField

                    size="small"

                    placeholder="Search Files..."

                    value={search}

                    onChange={(e) =>
                        setSearch(e.target.value)
                    }

                />

                

            </div>

        </div>

        <div className="table-container">

           <DataGrid
    rows={filteredFiles}
    columns={columns}
    loading={loading}
    pageSizeOptions={[5, 10, 20]}
    initialState={{
        pagination: {
            paginationModel: {
                pageSize: 5
            }
        }
    }}
    disableRowSelectionOnClick
    slots={{
        noRowsOverlay: () => (
            <div
                style={{
                    display: "flex",
                    justifyContent: "center",
                    alignItems: "center",
                    height: "100%",
                    fontSize: "16px",
                    color: "#777"
                }}
            >
                No files found.
            </div>
        )
    }}
    sx={{
        border: 0,
        "& .MuiDataGrid-columnHeader": {
            backgroundColor: "#FF5A00",
            color: "#FFFFFF"
        },
        "& .MuiDataGrid-columnHeaders": {
            backgroundColor: "#FF5A00"
        },
        "& .MuiDataGrid-columnHeaderTitle": {
            color: "#FFFFFF",
            fontWeight: "bold"
        },
        "& .MuiDataGrid-row:hover": {
            backgroundColor: "#FFF4ED"
        }
    }}
/>


        </div>

        <FileDetailsDialog

            open={viewOpen}

            onClose={() => setViewOpen(false)}

            file={selectedFile}

        />
        <Dialog
    open={deleteOpen}
    onClose={() => setDeleteOpen(false)}
>

    <DialogTitle>

        Delete File

    </DialogTitle>

   <DialogContent>

    Are you sure you want to delete

    <strong> {selectedFile?.originalFileName} </strong>?

    <br /><br />

    This action cannot be undone.

</DialogContent>

    <DialogActions>

        <Button
            onClick={() => setDeleteOpen(false)}
        >
            Cancel
        </Button>

        <Button
            color="error"
            variant="contained"
            onClick={handleDeleteConfirm}
        >
            Delete
        </Button>

    </DialogActions>

</Dialog>

<Dialog
    open={copyOpen}
    onClose={() => setCopyOpen(false)}
    fullWidth
    maxWidth="sm"
>
    <DialogTitle>
        Copy File
    </DialogTitle>

    <DialogContent>

        <Typography sx={{ mb: 2 }}>

            <strong>File :</strong> {selectedCopyFile?.originalFileName ||selectedCopyFile?.fileName }

        </Typography>

        <FormControl fullWidth>

            <InputLabel>
                Target Volume
            </InputLabel>

            <Select
                value={targetVolumeId}
                label="Target Volume"
                onChange={(e) =>
                    setTargetVolumeId(e.target.value)
                }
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

    </DialogContent>

    <DialogActions>

        <Button
            onClick={() => setCopyOpen(false)}
        >
            Cancel
        </Button>

        <Button
    variant="contained"
    color="primary"
    disabled={!targetVolumeId}
    onClick={() => {

        if (selectedCopyVersion) {

            handleCopyVersionConfirm();

        } else {

            handleCopy();

        }

    }}
>
    Copy
</Button>

    </DialogActions>

</Dialog>

<Dialog
    open={versionOpen}
    onClose={() => setVersionOpen(false)}
    fullWidth
    maxWidth="sm"
>

    <DialogTitle>

        Version History

    </DialogTitle>

    <DialogContent>

        {versions.map((version) => (

            <Box
                key={version.id}
                sx={{
                    display: "flex",
                    justifyContent: "space-between",
                    alignItems: "center",
                    mb: 2,
                    p: 1,
                    borderBottom: "1px solid #eee"
                }}
            >

                <Box>

    <Typography
        component="div"
        sx={{
            display: "flex",
            alignItems: "center",
            gap: 1
        }}
    >
        <span>Version {version.version}</span>

        {version.latest && (

            <Chip
                label="Latest"
                color="success"
                size="small"
            />

        )}

    </Typography>

    <Typography variant="body2">
        Uploaded By : {version.uploadedBy}
    </Typography>

    <Typography variant="body2">
        {new Date(version.uploadedAt).toLocaleString()}
    </Typography>

</Box>

                <Button
    variant="outlined"
    onClick={() => handleVersionDownload(version)}
>
    Download
</Button>

<Button
    variant="outlined"
    onClick={() => handleCopyVersion(version)}
>
    Copy
</Button>

<Button
    color="error"
    variant="outlined"
    onClick={() => handleDeleteVersion(version)}
>
    Delete
</Button>



            </Box>

        ))}

    </DialogContent>

    <DialogActions>

        <Button
            onClick={() => setVersionOpen(false)}
        >
            Close
        </Button>

    </DialogActions>

</Dialog>


</div>

);

}

export default Files;