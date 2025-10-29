import { Box, useTheme } from "@mui/material";
import { useTranslation } from "react-i18next";
import Header from "../../components/header";
import { tokens } from "../../theme";
import DebtDetails from "./DebtDetails";
import FinanceDiff from "./FinanceDiff";
import FinanceReportDetails from "./FinanceReportDetails";
import StudentDetails from "./StudentDetails";

const Dashboard = () => {
  const theme = useTheme();
  const colors = tokens(theme.palette.mode);
  const { t } = useTranslation();

  return (
    <Box>
      {/* HEADER */}
      <Box display="flex" justifyContent="space-between" alignItems="center">
        <Header title={t("header.title.label")} />
      </Box>

      {/* GRID & CHARTS */}
      <Box display="grid" gridTemplateColumns="repeat(12, 1fr)" gridAutoRows="140px" gap="20px">
        {/* ROW 1 */}
        <Box
          gridColumn="span 7"
          gridRow="span 4"
          backgroundColor={colors.primary[400]}
          display="flex"
          alignItems="center"
          justifyContent="center">
          <Box height="40vh" m="-20px 0 0 0">
            <StudentDetails />
          </Box>
        </Box>
        <Box
          gridColumn="span 5"
          gridRow="span 4"
          backgroundColor={colors.primary[400]}
          overflow="auto">
          <Box
            mt="25px"
            p="0 30px"
            display="flex "
            justifyContent="space-between"
            alignItems="center"></Box>
          <Box height="40vh" m="-20px 0 0 0">
            <FinanceReportDetails />
          </Box>
        </Box>

        {/* ROW 2 */}
        <Box gridColumn="span 7" gridRow="span 4" backgroundColor={colors.primary[400]}>
          <Box
            mt="25px"
            p="0 30px"
            display="flex "
            justifyContent="space-between"
            alignItems="center"></Box>
          <Box height="40vh" m="-20px 0 0 0">
            <FinanceDiff />
          </Box>
        </Box>
        <Box
          gridColumn="span 5"
          gridRow="span 4"
          backgroundColor={colors.primary[400]}
          overflow="auto">
          <Box
            mt="25px"
            p="0 30px"
            display="flex "
            justifyContent="space-between"
            alignItems="center"></Box>
          <Box height="40vh" m="-20px 0 0 0">
            <DebtDetails />
          </Box>
        </Box>
      </Box>
    </Box>
  );
};

export default Dashboard;
