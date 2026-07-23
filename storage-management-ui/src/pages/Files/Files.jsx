import { useEffect, useState } from "react";

import {
    getAllFiles,
    deleteFile,
    downloadFile,
    copyFile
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

import Snackbar from "@mui/material/Snackbar";
import Alert from "@mui/material/Alert";

import Dialog from "@mui/material/Dialog";
import DialogTitle from "@mui/material/DialogTitle";
import DialogContent from "@mui/material/DialogContent";
import DialogActions from "@mui/material/DialogActions";

import FormControl from "@mui/material/FormControl";
import InputLabel from "@mui/material/InputLabel";
import Select from "@mui/material/Select";
import MenuItem from "@mui/material/MenuItem";
import Typography from "@mui/material/Typography";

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

const [selectedCopyFile, setSelectedCopyFile] = useState(null);

const [targetVolumeId, setTargetVolumeId] = useState("");

const [volumes, setVolumes] = useState([]);

    const [snackbar, setSnackbar] = useState({

    open: false,

    message: "",

    severity: "success"

});

    useEffect(() => {

        loadFiles();

    }, []);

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

        await deleteFile(selectedFile.id);

        setDeleteOpen(false);

        setSelectedFile(null);

        setSnackbar({

            open: true,

            message: "File deleted successfully.",

            severity: "success"

        });

        loadFiles();

    }

    catch (error) {

        console.error(error);

        setSnackbar({

            open: true,

            message:
                error.response?.data?.message ||
                "Failed to delete file.",

            severity: "error"

        });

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

        setTargetVolumeId("");

        setCopyOpen(true);

    } catch (error) {

        console.error(error);

        setSnackbar({

            open: true,

            message: "Failed to load volumes.",

            severity: "error"

        });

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

        setSnackbar({

            open: true,

            message: response.message,

            severity: "success"

        });

    } catch (error) {

        console.error(error);

        setSnackbar({

            open: true,

            message:
                error.response?.data?.message ||
                "File copy failed.",

            severity: "error"

        });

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
    width: 210,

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
            onClick={handleCopy}
        >
            Copy
        </Button>

    </DialogActions>

</Dialog>

<Snackbar
    open={snackbar.open}
    autoHideDuration={3000}
    onClose={() =>
        setSnackbar({
            ...snackbar,
            open: false
        })
    }
>
    <Alert
        severity={snackbar.severity}
        variant="filled"
        onClose={() =>
            setSnackbar({
                ...snackbar,
                open: false
            })
        }
    >
        {snackbar.message}
    </Alert>
</Snackbar>

</div>

);

}

export default Files;