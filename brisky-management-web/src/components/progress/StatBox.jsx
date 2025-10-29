import { Box, Typography, useTheme } from "@mui/material";
import { tokens } from "../../theme";
import ProgressCircle from "./ProgressCircle";

const StatBox = ({ title, subtitle, icon, progress, increase, showProgress = true, color }) => {
  const theme = useTheme();
  const themedColors = tokens(theme.palette.mode);

  return (
    <Box width="100%" m="0 30px">
      <Box display="flex" justifyContent="space-between">
        <Box>
          {icon}
          <Typography
            variant="h4"
            fontWeight="bold"
            sx={{ color: color || themedColors.grey[100] }}>
            {title}
          </Typography>
        </Box>
        {showProgress && (
          <Box>
            <ProgressCircle progress={progress} />
          </Box>
        )}
      </Box>
      <Box display="flex" justifyContent="space-between" mt="2px">
        <Typography variant="h5" sx={{ color: color || themedColors.blueAccent[500] }}>
          {subtitle}
        </Typography>
        {increase && (
          <Typography variant="h5" fontStyle="italic" sx={{ color: themedColors.greenAccent[600] }}>
            {increase}
          </Typography>
        )}
      </Box>
    </Box>
  );
};

export default StatBox;
