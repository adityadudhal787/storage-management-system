import { useEffect, useState } from "react";

import DashboardCard from "../../components/DashboardCard/DashboardCard";

import { getDashboardSummary } from "../../services/dashboardService";

import "./Dashboard.css";

function Dashboard() {

    const [dashboard, setDashboard] = useState({

        totalVolumes: 0,

        totalFiles: 0,

        totalStorage: "0 MB",

        usedStorage: "0 MB",

        freeStorage: "0 MB"

    });

    useEffect(() => {

        loadDashboard();

    }, []);

    const loadDashboard = async () => {

        try {

            const response = await getDashboardSummary();

            console.log("Dashboard :", response);

            setDashboard(response);

        } catch (error) {

            console.error(error);

        }

    };

    return (

        <>

            <h1>Dashboard</h1>

            <br />

            <div className="dashboard-grid">

                <DashboardCard
                    title="Total Volumes"
                    value={dashboard.totalVolumes}
                />

                <DashboardCard
                    title="Total Files"
                    value={dashboard.totalFiles}
                />

                <DashboardCard
                    title="Used Storage"
                    value={dashboard.usedStorage}
                />

                <DashboardCard
                    title="Free Storage"
                    value={dashboard.freeStorage}
                />

            </div>

        </>

    );

}

export default Dashboard;