import {
  Box,
  FormControl,
  Grid,
  InputLabel,
  MenuItem,
  Select,
  Skeleton,
  useTheme
} from "@mui/material";
import { ResponsiveBar } from "@nivo/bar";
import moment from "moment";
import { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import UrlPaths from "../../constants/UrlPaths";
import { getWithoutLoading } from "../../services/HttpClient";
import { branchInfo } from "../../signals";
import { tokens } from "../../theme";
import { getMonthOptions } from "../../utils/TimeUtil";

const STATISTICS = [
  {
    key: "financialSummary.table.field.expectedRevenue.label",
    revenue: 0
  },
  {
    key: "financialSummary.table.field.actualRevenue.label",
    revenue: 0
  },
  {
    key: "financialSummary.table.field.revenueDiff.label",
    revenue: 0
  }
];

const DEFAULT_SEARCH_CRITERIA = {
  fromMonthYear: moment().month() + "|" + moment().isoWeekYear(),
  toMonthYear: moment().month() + "|" + moment().isoWeekYear(),
  from: moment().startOf("month"),
  to: moment().endOf("month")
};

const FinanceDiff = () => {
  const theme = useTheme();
  const colors = tokens(theme.palette.mode);
  const { t } = useTranslation();

  const [summary, setSummary] = useState([]);
  const [selectedMonth, setSelectedMonth] = useState([]);
  const [fetching, setFetching] = useState(false);
  const [searchCriteria, setSearchCriteria] = useState(DEFAULT_SEARCH_CRITERIA);

  useEffect(() => {
    if (branchInfo.value.uuid) {
      refreshData();
    }
  }, [branchInfo.value]);

  const refreshData = () => {
    setFetching(true);
    getWithoutLoading(`${UrlPaths.ADMIN}/statistics/${branchInfo.value.uuid}/financialSummary`)
      .then((res) => {
        const summaryDetails = res.reduce((summary, { details }) => {
          return details.map(({ month, expectedRevenue, actualRevenue }) => {
            const target = summary.find((x) => month === x.month);
            return {
              month,
              expectedRevenue: expectedRevenue + (target?.expectedRevenue || 0),
              actualRevenue: actualRevenue + (target?.actualRevenue || 0)
            };
          });
        }, []);
        setSummary(summaryDetails);
        updateStatistics(summaryDetails, moment().month() + 1);
        setFetching(false);
      })
      .catch((err) => {
        console.debug(err);
        setFetching(false);
      });
  };

  const handleMonthChange = (monthYear) => {
    const { from, to, month } = getMonthOptions().find(({ month, year }) => {
      return month + "|" + year === monthYear;
    });
    setSearchCriteria({
      ...searchCriteria,
      from,
      to,
      toMonthYear: monthYear
    });
    updateStatistics(summary, month + 1);
  };

  const updateStatistics = (summaryByMonths, month) => {
    const data = (summaryByMonths || []).filter((x) => x.month === month);
    setSelectedMonth(
      data.map(({ expectedRevenue, actualRevenue }) => ({
        month: t("financeReport.table.field.monthValue.label", {
          month
        }),
        [t("financialSummary.table.field.expectedRevenue.label")]: expectedRevenue || 0,
        [t("financialSummary.table.field.actualRevenue.label")]: actualRevenue || 0,
        [t("financialSummary.table.field.revenueDiff.label")]: Math.abs(
          (expectedRevenue || 0) - (actualRevenue || 0)
        )
      }))
    );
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
                    {getMonthOptions().map(({ month, year }, index) => (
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
          <Box backgroundColor={colors.primary[400]} height="50vh" width="30vw" mb="0.5rem">
            <ResponsiveBar
              data={selectedMonth}
              valueFormat=" >($,.0f"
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
              indexBy="month"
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
      )}
    </>
  );
};

export default FinanceDiff;
