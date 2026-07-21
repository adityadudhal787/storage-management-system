import axios from "axios";
import API_BASE_URL from "../config/api";

export const getAllVolumes = async () => {

    const token = localStorage.getItem("accessToken");

    const response = await axios.get(

        `${API_BASE_URL}/v1/volumes`,

        {
            headers: {
                Authorization: `Bearer ${token}`
            }
        }

    );

    return response.data;

};

export const createVolume = async (volume) => {

    const token = localStorage.getItem("accessToken");

    const response = await axios.post(

        `${API_BASE_URL}/v1/volumes`,

        volume,

        {

            headers: {

                Authorization: `Bearer ${token}`

            }

        }

    );

    return response.data;

};

export const updateVolume = async (id, volume) => {

    const token = localStorage.getItem("accessToken");

    const response = await axios.put(

        `${API_BASE_URL}/v1/volumes/${id}`,

        volume,

        {

            headers: {

                Authorization: `Bearer ${token}`

            }

        }

    );

    return response.data;

};
export const deleteVolume = async (id) => {

    const token = localStorage.getItem("accessToken");

    await axios.delete(

        `${API_BASE_URL}/v1/volumes/${id}`,

        {

            headers: {

                Authorization: `Bearer ${token}`

            }

        }

    );

};