import { useEffect, useState } from "react";

import { DataGrid } from "@mui/x-data-grid";

//import { getAllVolumes } from "../../services/volumeService";

import "./Volumes.css";

import Chip from "@mui/material/Chip";
import IconButton from "@mui/material/IconButton";
import TextField from "@mui/material/TextField";
import MenuItem from "@mui/material/MenuItem";
import Button from "@mui/material/Button";

import EditIcon from "@mui/icons-material/Edit";
import DeleteIcon from "@mui/icons-material/Delete";
import Grid from "@mui/material/Grid";
import {
    getAllVolumes,
    createVolume,
    updateVolume,
    deleteVolume
} from "../../services/volumeService";

import CircularProgress from "@mui/material/CircularProgress";
import Dialog from "@mui/material/Dialog";
import DialogTitle from "@mui/material/DialogTitle";
import DialogContent from "@mui/material/DialogContent";
import DialogActions from "@mui/material/DialogActions";
import DialogContentText from "@mui/material/DialogContentText";

import Snackbar from "@mui/material/Snackbar";
import Alert from "@mui/material/Alert";

function Volumes() {

    const [volumes, setVolumes] = useState([]);
    const [search, setSearch] = useState("");
    const [open, setOpen] = useState(false);
    const [errors, setErrors] = useState({});
    const [loading, setLoading] = useState(false);
    const [isEditMode, setIsEditMode] = useState(false);

    const [deleteDialogOpen, setDeleteDialogOpen] = useState(false);

    const [volumeToDelete, setVolumeToDelete] = useState(null);

    const [deleteLoading, setDeleteLoading] = useState(false);

    const [selectedVolumeId, setSelectedVolumeId] = useState(null);

    const [formData, setFormData] = useState({

    name: "",

    host: "",

    ipAddress: "",

    path: "",

    status: "ACTIVE",

    maxSize: "",

    operatingSystem: "WINDOWS"

});
    const [snackbar, setSnackbar] = useState({

    open: false,

    message: "",

    severity: "success"

});

    useEffect(() => {

        loadVolumes();

    }, []);

    const loadVolumes = async () => {

        try {

            const response = await getAllVolumes();

            console.table(response);

            setVolumes(response);

        }

        catch (error) {

            console.error(error);

        }

    };
    const validateForm = () => {

    const newErrors = {};

    if (!formData.name.trim())
        newErrors.name = "Volume Name is required";

    if (!formData.host.trim())
        newErrors.host = "Host is required";

    if (!formData.ipAddress.trim())
        newErrors.ipAddress = "IP Address is required";

    if (!formData.path.trim())
        newErrors.path = "Path is required";

    if (!formData.maxSize || formData.maxSize <= 0)
        newErrors.maxSize = "Maximum Size must be greater than 0";

    setErrors(newErrors);

    return Object.keys(newErrors).length === 0;
};
const handleChange = (field, value) => {

    setFormData((prev) => ({

        ...prev,

        [field]: value

    }));

    setErrors((prev) => ({

        ...prev,

        [field]: ""

    }));

};

const handleEdit = (volume) => {

    setIsEditMode(true);

    setSelectedVolumeId(volume.id);

    setErrors({});

    setFormData({

        name: volume.name,

        host: volume.host,

        ipAddress: volume.ipAddress,

        path: volume.path,

        status: volume.status,

        maxSize: volume.maxSize,

        operatingSystem: volume.operatingSystem

    });

    setOpen(true);

};
const handleDeleteClick = (volume) => {

    setVolumeToDelete(volume);

    setDeleteDialogOpen(true);

};

const resetForm = () => {

    setIsEditMode(false);

    setSelectedVolumeId(null);

    setErrors({});

    setFormData({

        name: "",

        host: "",

        ipAddress: "",

        path: "",

        status: "ACTIVE",

        maxSize: "",

        operatingSystem: "WINDOWS"

    });

};

const confirmDelete = async () => {

    try {

        setDeleteLoading(true);

        await deleteVolume(volumeToDelete.id);

        setSnackbar({

            open: true,

            message: "Volume Deleted Successfully",

            severity: "success"

        });

        setDeleteDialogOpen(false);

        setVolumeToDelete(null);

        loadVolumes();

    }

    catch (error) {

        setSnackbar({

            open: true,

            message:
                error.response?.data?.message ||
                "Failed to delete volume",

            severity: "error"

        });

    }

    finally {

        setDeleteLoading(false);

    }

};
const handleCreateVolume = async () => {

    try {

        if (!validateForm()) {
            return;
        }

        setLoading(true);

        if (isEditMode) {

            await updateVolume(selectedVolumeId, formData);

            setSnackbar({
                open: true,
                message: "Volume Updated Successfully",
                severity: "success"
            });

        } else {

            await createVolume(formData);

            setSnackbar({
                open: true,
                message: "Volume Created Successfully",
                severity: "success"
            });

        }

        setOpen(false);

        await loadVolumes();

        resetForm();

        setFormData({
            name: "",
            host: "",
            ipAddress: "",
            path: "",
            status: "ACTIVE",
            maxSize: "",
            operatingSystem: "WINDOWS"
        });

    } catch (error) {

        console.error(error);

        let message = "Volume operation failed.";

        if (error.response?.data) {

            const data = error.response.data;

            if (
                data.requestedSizeMB !== undefined &&
                data.remainingReservableMB !== undefined
            ) {

                message =
                    `${data.message}\n\n` +
                    `Requested Size : ${data.requestedSizeMB} MB\n` +
                    `Remaining Reservable : ${data.remainingReservableMB} MB`;

            } else if (data.message) {

                message = data.message;

            }

        }

        setSnackbar({
            open: true,
            message,
            severity: "error"
        });

    } finally {

        setLoading(false);

    }

};

    const columns = [

    {
        field: "name",
        headerName: "Volume Name",
        flex: 1.4
    },

    {
        field: "host",
        headerName: "Host",
        flex: 1
    },

    {
        field: "ipAddress",
        headerName: "IP Address",
        flex: 1
    },

    {
        field: "path",
        headerName: "Path",
        flex: 1
    },

    {
        field: "status",
        headerName: "Status",
        flex: 1,

        renderCell: (params) => (

            <Chip

                label={params.value}

                color={params.value === "ACTIVE" ? "success" : "error"}

                size="small"

            />

        )

    },

   {
    field: "maxSize",
    headerName: "Max Size",
    flex: 1,

    renderCell: (params) => {

        const size = params.value;

        if (size >= 1024) {

            return (size / 1024).toFixed(2) + " GB";

        }

        return size + " MB";

    }

}
,
{
    field: "availableSize",
    headerName: "Available Size",
    flex: 1,

    renderCell: (params) => {

        const size = params.value;

        if (size >= 1024) {

            return (size / 1024).toFixed(2) + " GB";

        }

        return size + " MB";

    }

},

    {
        field: "operatingSystem",
        headerName: "OS",
        flex: 1,

        renderCell: (params) => (

            <Chip

                label={params.value}

                variant="outlined"

                size="small"

                color="warning"

            />

        )

    },

    {
        field: "actions",
        headerName: "Actions",
        sortable: false,
        filterable: false,
        width: 120,

      renderCell: (params) => (

    <>
        <IconButton
            color="primary"
            onClick={() => handleEdit(params.row)}
        >
            <EditIcon />
        </IconButton>

       <IconButton

    color="error"

    onClick={() => handleDeleteClick(params.row)}

>

    <DeleteIcon />

</IconButton>

    </>

)

    }

];


const filteredVolumes = volumes.filter((volume) =>

    volume.name.toLowerCase().includes(search.toLowerCase()) ||

    volume.host.toLowerCase().includes(search.toLowerCase()) ||

    volume.ipAddress.toLowerCase().includes(search.toLowerCase()) ||

    volume.path.toLowerCase().includes(search.toLowerCase())

);

    return (

        <div className="volumes-page">

           <div className="page-header">

    <h1>Volumes</h1>

    <div className="header-actions">

        <TextField

            size="small"

            placeholder="Search Volume..."

            value={search}

            onChange={(e) => setSearch(e.target.value)}

        />

       <button

    className="create-btn"

 onClick={() => {

    resetForm();

    setOpen(true);

}}


>

    + Create Volume

</button>


    </div>

</div>

            <div className="table-container">

    <DataGrid
        rows={filteredVolumes}
        columns={columns}
        pageSizeOptions={[5, 10, 20]}
        initialState={{
            pagination: {
                paginationModel: {
                    pageSize: 5
                }
            }
        }}
        disableRowSelectionOnClick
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
                fontWeight: "bold",
                fontSize: "15px"
            },

            "& .MuiDataGrid-row:hover": {
                backgroundColor: "#FFF4ED"
            },

            "& .MuiDataGrid-cell": {
                fontSize: "14px"
            },

            "& .MuiDataGrid-footerContainer": {
                borderTop: "1px solid #ddd"
            }
        }}
    />

</div>

<Dialog
    open={open}
    onClose={() => {

        resetForm();

        setOpen(false);

    }}
    maxWidth="md"
    fullWidth
>

<DialogTitle>

    {isEditMode ? "Edit Volume" : "Create Volume"}

</DialogTitle>

    <DialogContent>

    <Grid container spacing={2} sx={{ mt: 1 }}>

        <Grid size={{ xs: 12, sm: 6 }}>

    <TextField
        required
        autoFocus
        margin="dense"
        label="Volume Name"
        fullWidth
        value={formData.name}
        error={!!errors.name}
        helperText={errors.name}
     onChange={(e) => handleChange("name", e.target.value)}


    />

</Grid>

      <Grid size={{ xs: 12, sm: 6 }}>

    <TextField
        required
        autoFocus
        margin="dense"
        label="Host"
        fullWidth
        value={formData.host}
        error={!!errors.host}
        helperText={errors.host}
       onChange={(e) => handleChange("host", e.target.value)}

    />

</Grid>


      <Grid size={{ xs: 12, sm: 6 }}>

    <TextField
        required
        autoFocus
        margin="dense"
        label="IP Address"
        fullWidth
        value={formData.ipAddress}
        error={!!errors.ipAddress}
        helperText={errors.ipAddress}
       onChange={(e) => handleChange("ipAddress", e.target.value)}


    />

</Grid>


      <Grid size={{ xs: 12, sm: 6 }}>

    <TextField
        required
        autoFocus
        margin="dense"
        label="Path"
        fullWidth
        value={formData.path}
        error={!!errors.path}
        helperText={errors.path}
       onChange={(e) => handleChange("path", e.target.value)}

    />

</Grid>


       <Grid size={{ xs: 12, sm: 6 }}>

    <TextField
        required
        autoFocus
        margin="dense"
        label="Max Size (MB)"
        type="number"
        fullWidth
        value={formData.maxSize}
        error={!!errors.maxSize}
        helperText={errors.maxSize}
      onChange={(e) => handleChange("maxSize", e.target.value)}

    />

</Grid>


        <Grid size={{ xs: 12, sm: 6 }}>

    <TextField
        select
        margin="dense"
        label="Status"
        fullWidth
        value={formData.status}
       onChange={(e) => handleChange("status", e.target.value)}

    >
        <MenuItem value="ACTIVE">ACTIVE</MenuItem>
        <MenuItem value="INACTIVE">INACTIVE</MenuItem>
    </TextField>

</Grid>

      <Grid size={{ xs: 12 }}>

    <TextField
        select
        margin="dense"
        label="Operating System"
        fullWidth
        value={formData.operatingSystem}
       onChange={(e) => handleChange("operatingSystem", e.target.value)}

    >
        <MenuItem value="WINDOWS">WINDOWS</MenuItem>
        <MenuItem value="LINUX">LINUX</MenuItem>
    </TextField>

</Grid>


    </Grid>

</DialogContent>


   <DialogActions sx={{ px: 3, pb: 2 }}>

    <Button
        color="inherit"
        onClick={() => setOpen(false)}
    >
        Cancel
    </Button>

    <Button

variant="contained"

disabled={loading}

onClick={handleCreateVolume}

sx={{

backgroundColor:"#FF5A00"

}}

>

{loading

    ? (isEditMode ? "Updating..." : "Saving...")

    : (isEditMode ? "Update" : "Save")

}


</Button>

</DialogActions>

</Dialog>

<Dialog

    open={deleteDialogOpen}

    onClose={() => {

        setDeleteDialogOpen(false);

        setVolumeToDelete(null);

    }}

>

    <DialogTitle>

        Delete Volume

    </DialogTitle>

    <DialogContent>

        <DialogContentText>

            Are you sure you want to delete

            <strong>

                {" "}{volumeToDelete?.name}

            </strong>

            ?

            <br /><br />

            This action cannot be undone.

        </DialogContentText>

    </DialogContent>

    <DialogActions>

        <Button

            onClick={() => {

                setDeleteDialogOpen(false);

                setVolumeToDelete(null);

            }}

        >

            Cancel

        </Button>

        <Button

            color="error"

            variant="contained"

            disabled={deleteLoading}

            onClick={confirmDelete}

        >

            {deleteLoading ? "Deleting..." : "Delete"}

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

    anchorOrigin={{

        vertical: "top",

        horizontal: "right"

    }}

>

  <Alert
    severity={snackbar.severity}
    variant="filled"
    sx={{ whiteSpace: "pre-line" }}
>
    {snackbar.message}
</Alert>

</Snackbar>

</div>

);
}

export default Volumes;