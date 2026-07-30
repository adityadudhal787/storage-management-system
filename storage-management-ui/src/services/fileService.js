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

export const copyVersion = async (versionId, targetVolumeId) => {

    const response = await axios.post(

        `${API_BASE_URL}/v1/files/versions/${versionId}/copy`,

        {
            targetVolumeId
        },

        {
            headers: {
                Authorization: `Bearer ${token()}`
            }
        }

    );

    return response.data;

};


export const getVersionHistory = async (fileId) => {

    const response = await axios.get(

        `${API_BASE_URL}/v1/files/${fileId}/versions`,

        {
            headers: {
                Authorization: `Bearer ${token()}`
            }
        }

    );

    return response.data;
};


export const deleteVersion = async (versionId) => {

    await axios.delete(

        `${API_BASE_URL}/v1/files/versions/${versionId}`,

        {
            headers: {
                Authorization: `Bearer ${token()}`
            }
        }

    );

};

export const deleteAllVersions = async (fileGroupId) => {

    return axios.delete(

        `${API_BASE_URL}/v1/files/all-versions/${fileGroupId}`,

        {
            headers: {
                Authorization: `Bearer ${token()}`
            }
        }

    );

};
export const getFilesByVolume = async (volumeId) => {

    const response = await axios.get(

        `${API_BASE_URL}/v1/files/volume/${volumeId}`,

        {
            headers: {
                Authorization: `Bearer ${token()}`
            }
        }

    );

    return response.data;

};