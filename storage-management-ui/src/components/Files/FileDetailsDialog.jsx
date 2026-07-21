import {
    Dialog,
    DialogTitle,
    DialogContent,
    DialogActions,
    Button,
    Typography,
    Divider,
    Box
} from "@mui/material";

import DescriptionIcon from "@mui/icons-material/Description";
import StorageIcon from "@mui/icons-material/Storage";
import PersonIcon from "@mui/icons-material/Person";
import CalendarTodayIcon from "@mui/icons-material/CalendarToday";
import FolderIcon from "@mui/icons-material/Folder";
import DownloadIcon from "@mui/icons-material/Download";

function FileDetailsDialog({ open, onClose, file }) {

    if (!file) return null;

    const formatSize = (bytes) => {

        if (bytes >= 1024 * 1024 * 1024)
            return (bytes / (1024 * 1024 * 1024)).toFixed(2) + " GB";

        if (bytes >= 1024 * 1024)
            return (bytes / (1024 * 1024)).toFixed(2) + " MB";

        if (bytes >= 1024)
            return (bytes / 1024).toFixed(2) + " KB";

        return bytes + " Bytes";
    };

    return (

        <Dialog
            open={open}
            onClose={onClose}
            maxWidth="sm"
            fullWidth
        >

            <DialogTitle
            THIS IS MY NEW DIALOG
                sx={{
                    fontWeight: "bold",
                    color: "#FF5A00"
                }}
            >
                📄 File Details
            </DialogTitle>

            <DialogContent>

                <Typography
                    sx={{
                        fontWeight: 600,
                        mb: 1,
                        mt: 1
                    }}
                >
                    Basic Information
                </Typography>

                <Divider sx={{ mb: 2 }} />

                <DetailRow
                    icon={<DescriptionIcon color="warning" />}
                    label="File Name"
                    value={file.fileName}
                />

                <DetailRow
                    icon={<StorageIcon color="warning" />}
                    label="Volume"
                    value={file.volumeName}
                />

                <DetailRow
                    icon={<PersonIcon color="warning" />}
                    label="Uploaded By"
                    value={file.uploadedBy}
                />

                <DetailRow
                    icon={<CalendarTodayIcon color="warning" />}
                    label="Upload Date"
                    value={new Date(file.uploadedAt).toLocaleString()}
                />

                <Typography
                    sx={{
                        fontWeight: 600,
                        mt: 4,
                        mb: 1
                    }}
                >
                    Storage Information
                </Typography>

                <Divider sx={{ mb: 2 }} />

                <DetailRow
                    icon={<StorageIcon color="warning" />}
                    label="File Size"
                    value={formatSize(file.fileSize)}
                />

                <DetailRow
                    icon={<DownloadIcon color="warning" />}
                    label="Downloads"
                    value={file.downloadCount}
                />

                <DetailRow
                    icon={<FolderIcon color="warning" />}
                    label="Storage Path"
                    value={file.storagePath}
                />

            </DialogContent>

            <DialogActions>

                <Button
                    onClick={onClose}
                    variant="contained"
                    sx={{
                        backgroundColor: "#FF5A00",
                        "&:hover": {
                            backgroundColor: "#E65100"
                        }
                    }}
                >
                    Close
                </Button>

            </DialogActions>

        </Dialog>

    );
}
console.log("NEW DIALOG COMPONENT");

function DetailRow({ icon, label, value }) {

    return (

        <Box
            sx={{
                display: "flex",
                alignItems: "flex-start",
                gap: 2,
                mb: 2
            }}
        >

            {icon}

            <Box>

                <Typography
                    variant="body2"
                    color="text.secondary"
                >
                    {label}
                </Typography>

                <Typography
                    variant="body1"
                    fontWeight={600}
                >
                    {value}
                </Typography>

            </Box>

        </Box>

    );
}

export default FileDetailsDialog;