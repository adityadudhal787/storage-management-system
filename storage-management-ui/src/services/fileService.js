import axios from "axios";
import API_BASE_URL from "../config/api";

const token = () => localStorage.getItem("accessToken");

export const getAllFiles = async () => {

    const response = await axios.get(

        `${API_BASE_URL}/v1/files`,

        {

            headers: {

                Authorization: `Bearer ${token()}`

            }

        }

    );

    return response.data;

};

export const deleteFile = async (id) => {

    await axios.delete(

        `${API_BASE_URL}/v1/files/${id}`,

        {

            headers: {

                Authorization: `Bearer ${token()}`

            }

        }

    );

};

export const downloadFile = async (id) => {

    const response = await axios.get(

        `${API_BASE_URL}/v1/files/download/${id}`,

        {

            responseType: "blob",

            headers: {

                Authorization: `Bearer ${token()}`

            }

        }

    );

    return response;

};

export const copyFile = async (fileId, targetVolumeId) => {

    const token = localStorage.getItem("accessToken");

    const response = await axios.post(

        `${API_BASE_URL}/v1/files/${fileId}/copy`,

        {
            targetVolumeId: targetVolumeId
        },

        {
            headers: {
                Authorization: `Bearer ${token}`
            }
        }

    );

    return response.data;

};
