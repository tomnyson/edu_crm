import { Edit } from "@mui/icons-material";
import AddCircleOutlineIcon from "@mui/icons-material/AddCircleOutline";
import { Box, Typography, useTheme } from "@mui/material";
import { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import { Button } from "../../../components/button";
import { DialogButtons } from "../../../components/dialog";
import Header from "../../../components/header";
import Status from "../../../components/status";
import Table from "../../../components/table";
import { get, post, put } from "../../../services/HttpClient";
import { branchInfo } from "../../../signals";
import { tokens } from "../../../theme";
import ClassroomDetailsDialog from "./ClassroomDetailsDialog";
import UrlPaths from "../../../constants/UrlPaths";

const Classrooms = () => {
  const theme = useTheme();
  const colors = tokens(theme.palette.mode);
  const { t } = useTranslation();

  const [classrooms, setClassrooms] = useState([]);
  const [openClassroomDialog, setOpenClassroomDialog] = useState(false);
  const [classroomDetails, setClassroomDetails] = useState(null);

  const courseColumns = [
    { field: "id", label: "classrooms.table.field.id.label" },
    {
      field: "classroomName",
      label: "classrooms.table.field.classroomName.label"
    },
    {
      field: "classroomType",
      label: "classrooms.table.field.classroomType.label",
      valueGetter: ({ classroomType }) => t(`classrooms.type.${classroomType}`)
    },
    {
      field: "description",
      label: "classrooms.table.field.description.label",
      sortable: false
    },
    {
      field: "status",
      label: "classrooms.table.field.status.label",
      align: "center",
      component: (rowData) => (
        <Status prefix="classrooms.status" postfix="label" status={rowData.status} />
      )
    }
  ];
  const rowActions = [
    {
      icon: <Edit />,
      tooltip: t("classrooms.button.edit"),
      action: (rowData) => {
        setOpenClassroomDialog(true);
        setClassroomDetails(rowData);
      }
    }
  ];

  useEffect(() => {
    if (branchInfo.value.uuid) {
      refreshData();
    }
  }, [branchInfo.value]);

  const refreshData = () => {
    get(`${UrlPaths.ADMIN}/classrooms?branchUuid=${branchInfo.value.uuid}`)
      .then((res) => {
        const classrooms = res.map((x, index) => ({
          ...x,
          id: index + 1
        }));
        setClassrooms(classrooms);
      })
      .catch(console.debug);
  };

  const handleClose = () => {
    setOpenClassroomDialog(false);
    setClassroomDetails(null);
  };

  return (
    <Box>
      {/* SEARCH & ACTIONS BAR */}
      <Box display="flex" justifyContent="space-between" alignItems="center">
        <Header title={t("header.title.label")} />
      </Box>
      <Box
        backgroundColor={colors.primary[400]}
        mb="0.5rem"
        p="0.5rem"
        justifyContent="space-between">
        <Typography variant="h3" fontWeight="bold" marginY="1rem">
          {t("classrooms.header.label")}
        </Typography>
        <Button
          startIcon={<AddCircleOutlineIcon />}
          variant="contained"
          color="success"
          sx={{
            marginBottom: "0.5rem"
          }}
          onClick={() => {
            setOpenClassroomDialog(true);
          }}>
          {t("classrooms.button.new")}
        </Button>
        <Table
          columnConfig={courseColumns}
          data={classrooms}
          showHeaderToolbar={false}
          rowActions={rowActions}
        />
      </Box>
      <ClassroomDetailsDialog
        open={openClassroomDialog}
        data={classroomDetails}
        onClose={handleClose}
        onConfirm={(res) => {
          if (!classroomDetails?.uuid) {
            post(`${UrlPaths.ADMIN}/classrooms`, res)
              .then(() => {
                refreshData();
                handleClose();
              })
              .catch(console.debug);
          } else {
            put(`${UrlPaths.ADMIN}/classrooms/${classroomDetails.uuid}`, res)
              .then(() => {
                refreshData();
                handleClose();
              })
              .catch(console.debug);
          }
        }}
        buttons={DialogButtons.CANCEL_CONFIRM}
        title={t(`classrooms.dialog.${classroomDetails?.uuid ? "update" : "new"}.title`, {
          classroomName: classroomDetails?.classroomName
        })}
      />
    </Box>
  );
};

export default Classrooms;
