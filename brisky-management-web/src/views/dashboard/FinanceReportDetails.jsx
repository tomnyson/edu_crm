import {
  Box,
  FormControl,
  Grid,
  InputLabel,
  MenuItem,
  Select,
  Skeleton,
  Typography,
  useTheme
} from "@mui/material";
import { ResponsivePie } from "@nivo/pie";
import moment from "moment";
import { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import UrlPaths from "../../constants/UrlPaths";
import { getWithoutLoading } from "../../services/HttpClient";
import { branchInfo } from "../../signals";
import { tokens } from "../../theme";
import { toVNDCurrency } from "../../utils/CurencyUtil";
import { getMonthOptionsIncludingLastYear } from "../../utils/TimeUtil";

const STATISTICS = [
  {
    type: "ITEM",
    totalAmount: 0
  },
  {
    type: "NEW",
    totalAmount: 0
  },
  {
    type: "RENEW",
    totalAmount: 0
  },
  {
    type: "VIRTUAL_CONTRACT",
    totalAmount: 0
  }
];

const PIE_COLORS = [
  {
    type: "ITEM",
    color: "hsl(162, 70%, 50%)"
  },
  {
    type: "NEW",
    color: "hsl(344, 70%, 50%)"
  },
  {
    type: "RENEW",
    color: "hsl(229, 70%, 50%)"
  },
  {
    type: "VIRTUAL_CONTRACT",
    color: "hsl(291, 70%, 50%)"
  }
];

const DEFAULT_SEARCH_CRITERIA = {
  fromMonthYear: moment().month() + "|" + moment().isoWeekYear(),
  toMonthYear: moment().month() + "|" + moment().isoWeekYear(),
  from: moment().startOf("month"),
  to: moment().endOf("month")
};

const FinanceReportDetails = ({ defaultExpanded }) => {
  const theme = useTheme();
  const colors = tokens(theme.palette.mode);
  const { t } = useTranslation();

  const [data, setData] = useState([
    {
      month: 1,
      statistics: STATISTICS
    }
  ]);
  const [fetching, setFetching] = useState(false);
  const [searchCriteria, setSearchCriteria] = useState(DEFAULT_SEARCH_CRITERIA);

  useEffect(() => {
    refreshData();
  }, [branchInfo.value, searchCriteria]);

  const refreshData = () => {
    if (branchInfo.value.uuid) {
      setFetching(true);
      getWithoutLoading(`${UrlPaths.ADMIN}/statistics/${branchInfo.value.uuid}/revenue`, {
        ...searchCriteria
      })
        .then((res) => {
          if (res) {
            setData(
              res.map(({ month, statistics }) => {
                const totalItemAmounts = statistics.reduce((itemsAmount, s) => {
                  itemsAmount += s.itemsAmount;
                  return itemsAmount;
                }, 0);
                return {
                  month,
                  statistics: STATISTICS.map((x) => {
                    const stat = statistics.find(({ type }) => type === x.type);
                    if (x.type === "ITEM") {
                      return {
                        type: "ITEM",
                        totalAmount: totalItemAmounts
                      };
                    }
                    if (stat) {
                      const { type, totalAmount, itemsAmount } = stat;
                      return {
                        type: type,
                        totalAmount: totalAmount - itemsAmount
                      };
                    } else {
                      return {
                        type: x.type,
                        totalAmount: 0
                      };
                    }
                  })
                };
              })
            );
          }
          setFetching(false);
        })
        .catch((err) => {
          console.debug(err);
          setFetching(false);
        });
    }
  };

  const handleMonthChange = (monthYear) => {
    const { from, to } = getMonthOptionsIncludingLastYear().find(({ month, year }) => {
      return month + "|" + year === monthYear;
    });
    setSearchCriteria({
      ...searchCriteria,
      from,
      to,
      toMonthYear: monthYear
    });
  };

  const getAllAmount = (data) => {
    return data.statistics.reduce((amount, { totalAmount }) => {
      amount += totalAmount;
      return amount;
    }, 0);
  };

  return (
    <>
      {fetching ? (
        <>
          <Skeleton animation="wave" />
          <Skeleton animation="wave" />
          <Skeleton animation="wave" />
        </>
      ) : (
        <>
          <Box
            backgroundColor={colors.primary[400]}
            display="flex"
            mb="0.5rem"
            p="0.5rem"
            justifyContent="space-between">
            <Grid
              item
              container
              xs={12}
              display="flex"
              mb="0.5rem"
              p="0.5rem"
              justifyContent="space-between">
              <Grid item xs={6}>
                <Typography variant="h5" fontWeight="600" color={colors.grey[100]}>
                  {t("financeReport.placeholder.monthlyIncome")}
                </Typography>
                <Typography variant="h3" fontWeight="bold" color={colors.greenAccent[500]}>
                  {toVNDCurrency(data.map(getAllAmount).reduce((amount, data) => amount + data, 0))}
                </Typography>
              </Grid>
              <Grid item xs={6}>
                <FormControl sx={{ width: "100%", paddingX: "0.5rem" }} size="small">
                  <InputLabel id="class-status-label" color="neutral">
                    {t("financeReport.placeholder.monthOptions")}
                  </InputLabel>
                  <Select
                    labelId="class-status-label"
                    id="class-status"
                    label={t("financeReport.placeholder.monthOptions")}
                    value={searchCriteria.toMonthYear}
                    onChange={(e) => handleMonthChange(e.target.value)}
                    MenuProps={{
                      style: { zIndex: 15002 }
                    }}
                    sx={{ width: "100%" }}>
                    {getMonthOptionsIncludingLastYear().map(({ month, year }, index) => (
                      <MenuItem key={index} value={month + "|" + year}>
                        {t("financeReport.monthOptions.label", {
                          month: month + 1,
                          year
                        })}
                      </MenuItem>
                    ))}
                  </Select>
                </FormControl>
              </Grid>
            </Grid>
          </Box>
          <Box backgroundColor={colors.primary[400]} height="50vh" width="25vw" mb="0.5rem">
            <ResponsivePie
              data={data[0].statistics.map(({ type, totalAmount }) => ({
                id: t(`financeReport.field.${type}.label`),
                label: t(`financeReport.field.${type}.label`),
                value: totalAmount,
                color: PIE_COLORS.find((x) => x.type === type).color
              }))}
              valueFormat=" >($,.0f"
              theme={{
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
              margin={{ top: 40, right: 80, bottom: 80, left: 80 }}
              innerRadius={0.5}
              padAngle={0.7}
              cornerRadius={3}
              activeOuterRadiusOffset={8}
              borderColor={{
                from: "color",
                modifiers: [["darker", 0.2]]
              }}
              arcLinkLabelsSkipAngle={10}
              arcLinkLabelsTextColor={colors.grey[100]}
              arcLinkLabelsThickness={2}
              arcLinkLabelsColor={{ from: "color" }}
              enableArcLabels={false}
              arcLabelsRadiusOffset={0.4}
              arcLabelsSkipAngle={7}
              arcLabelsTextColor={{
                from: "color",
                modifiers: [["darker", 2]]
              }}
              defs={[
                {
                  id: "dots",
                  type: "patternDots",
                  background: "inherit",
                  color: "rgba(255, 255, 255, 0.3)",
                  size: 4,
                  padding: 1,
                  stagger: true
                },
                {
                  id: "lines",
                  type: "patternLines",
                  background: "inherit",
                  color: "rgba(255, 255, 255, 0.3)",
                  rotation: -45,
                  lineWidth: 6,
                  spacing: 10
                }
              ]}
              legends={[
                {
                  anchor: "bottom",
                  direction: "column",
                  justify: false,
                  translateX: 0,
                  translateY: 56,
                  itemsSpacing: 0,
                  itemWidth: 100,
                  itemHeight: 18,
                  itemTextColor: "#999",
                  itemDirection: "left-to-right",
                  itemOpacity: 1,
                  symbolSize: 18,
                  symbolShape: "circle",
                  effects: [
                    {
                      on: "hover",
                      style: {
                        itemTextColor: "#000"
                      }
                    }
                  ]
                }
              ]}
            />
            )
          </Box>
        </>
      )}
    </>
  );
};

export default FinanceReportDetails;
