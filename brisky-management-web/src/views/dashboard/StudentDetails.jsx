import { useTheme } from "@emotion/react";
import EditNoteIcon from "@mui/icons-material/EditNote";
import GroupsIcon from "@mui/icons-material/Groups";
import SchoolIcon from "@mui/icons-material/School";
import { Box } from "@mui/material";
import { ResponsiveBar } from "@nivo/bar";
import { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import StatBox from "../../components/progress/StatBox";
import UrlPaths from "../../constants/UrlPaths";
import { get } from "../../services/HttpClient";
import { branchInfo } from "../../signals";
import { tokens } from "../../theme";

const STATISTICS = [
  {
    key: "dashboard.studentDetails.STD_ACTIVE.label"
  },
  {
    key: "dashboard.studentDetails.STD_IN_DEBT.label"
  },
  {
    key: "dashboard.studentDetails.STD_TRIAL.label"
  },
  {
    key: "dashboard.studentDetails.STD_LOA.label"
  },
  {
    key: "dashboard.studentDetails.STD_INACTIVE.label"
  },
  {
    key: "dashboard.studentDetails.STD_NEW.label"
  }
];

const StudentDetails = ({ defaultExpanded }) => {
  const theme = useTheme();
  const colors = tokens(theme.palette.mode);
  const { t } = useTranslation();

  const [classes, setClasses] = useState([]);
  const [students, setStudents] = useState({});
  const pagination = { pageNumber: 0, pageSize: 100 };

  useEffect(() => {
    if (branchInfo.value.uuid) {
      refreshData();
    }
  }, [branchInfo.value]);

  const refreshData = async () => {
    await Promise.all([
      get(UrlPaths.CLASSES, {
        branchUuid: branchInfo.value.uuid,
        ...pagination
      }),
      get(UrlPaths.STUDENTS, {
        compactLoad: false,
        branchUuid: branchInfo.value.uuid,
        pageNumber: 0,
        pageSize: 1000
      })
    ])
      .then(([classes, students]) => {
        setClasses(classes.results);
        const totalStudents = students.results.filter((x) => x.status !== "STD_LIM"); // ignore student Leave in Month
        setStudents({
          data: totalStudents,
          title: t("dashboard.studentDetails.student.label"),
          total: totalStudents.length,
          [t("dashboard.studentDetails.STD_ACTIVE.label")]: totalStudents.filter(
            ({ status }) => status === "STD_ACTIVE"
          ).length,
          [t("dashboard.studentDetails.STD_IN_DEBT.label")]: totalStudents.filter(
            ({ status }) => status === "STD_IN_DEBT"
          ).length,
          [t("dashboard.studentDetails.STD_TRIAL.label")]: totalStudents.filter(
            ({ status }) => status === "STD_TRIAL" || status === "STD_TRIAL_IN_DEBT"
          ).length,
          [t("dashboard.studentDetails.STD_LOA.label")]: totalStudents.filter(
            ({ status }) => status === "STD_LOA"
          ).length,
          [t("dashboard.studentDetails.STD_INACTIVE.label")]: totalStudents.filter(
            ({ status }) => status === "STD_INACTIVE"
          ).length,
          [t("dashboard.studentDetails.STD_NEW.label")]: totalStudents.filter(
            ({ status }) => status === "STD_NEW"
          ).length
        });
      })
      .catch(console.debug);
  };

  return (
    <>
      <Box
        backgroundColor={colors.primary[400]}
        display="flex"
        mb="0.5rem"
        p="0.5rem"
        justifyContent="space-between">
        <StatBox
          title={students.total}
          subtitle={t("dashboard.studentDetails.totalStudents.label")}
          color={colors.greenAccent[400]}
          showProgress={false}
          icon={<SchoolIcon sx={{ color: colors.primary[600], fontSize: "26px" }} />}
        />
        <StatBox
          title={classes.length}
          subtitle={t("dashboard.studentDetails.totalClass.label")}
          showProgress={false}
          color={colors.greenAccent[400]}
          icon={<EditNoteIcon sx={{ color: colors.primary[600], fontSize: "26px" }} />}
        />
        <StatBox
          title={((students.total || 0) / (classes.length || 1)).toFixed(2)}
          showProgress={false}
          color={colors.greenAccent[400]}
          subtitle={t("dashboard.studentDetails.average.label")}
          icon={<GroupsIcon sx={{ color: colors.primary[600], fontSize: "26px" }} />}
        />
      </Box>
      <Box backgroundColor={colors.primary[400]} height="40vh" width="40vw" mb="0.5rem">
        <ResponsiveBar
          data={[students]}
          theme={{
            // added
            axis: {
              domain: {
                line: {
                  stroke: colors.grey[100]
                }
              },
              legend: {
                text: {
                  fill: colors.grey[100]
                }
              },
              ticks: {
                line: {
                  stroke: colors.grey[100],
                  strokeWidth: 1
                },
                text: {
                  fill: colors.grey[100]
                }
              }
            },
            legends: {
              text: {
                fill: colors.grey[100]
              }
            }
          }}
          keys={STATISTICS.map(({ key }) => t(key))}
          groupMode="grouped"
          indexBy="title"
          margin={{ top: 50, right: 130, bottom: 50, left: 60 }}
          padding={0.3}
          valueScale={{ type: "linear" }}
          indexScale={{ type: "band", round: true }}
          colors={{ scheme: "nivo" }}
          defs={[
            {
              id: "dots",
              type: "patternDots",
              background: "inherit",
              color: "#38bcb2",
              size: 4,
              padding: 1,
              stagger: true
            },
            {
              id: "lines",
              type: "patternLines",
              background: "inherit",
              color: "#eed312",
              rotation: -45,
              lineWidth: 6,
              spacing: 10
            }
          ]}
          borderColor={{
            from: "color",
            modifiers: [["darker", 1.6]]
          }}
          axisTop={null}
          axisRight={null}
          axisBottom={{
            tickSize: 5,
            tickPadding: 5,
            tickRotation: 0,
            legend: undefined,
            legendPosition: "middle",
            legendOffset: 32
          }}
          axisLeft={{
            tickSize: 5,
            tickPadding: 5,
            tickRotation: 0,
            legend: undefined,
            legendPosition: "middle",
            legendOffset: -40
          }}
          enableLabel={false}
          labelSkipWidth={12}
          labelSkipHeight={12}
          labelTextColor={{
            from: "color",
            modifiers: [["darker", 1.6]]
          }}
          legends={[
            {
              dataFrom: "keys",
              anchor: "bottom",
              direction: "column",
              justify: false,
              translateX: 200,
              translateY: 0,
              itemsSpacing: 2,
              itemWidth: 100,
              itemHeight: 20,
              itemDirection: "left-to-right",
              itemOpacity: 0.85,
              symbolSize: 20,
              effects: [
                {
                  on: "hover",
                  style: {
                    itemOpacity: 1
                  }
                }
              ]
            }
          ]}
          role="application"
        />
      </Box>
    </>
  );
};

export default StudentDetails;
