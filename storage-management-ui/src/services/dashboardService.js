import axios from "axios";
import API_BASE_URL from "../config/api";

export const getDashboardSummary = async () => {

    const token = localStorage.getItem("accessToken");

    const response = await axios.get(

        `${API_BASE_URL}/v1/dashboard`,

        {
            headers: {
                Authorization: `Bearer ${token}`
            }
        }

    );

    return response.data;

};