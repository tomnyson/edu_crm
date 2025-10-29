import { Box, Grid, Skeleton, Typography, useTheme } from "@mui/material";
import { ResponsivePie } from "@nivo/pie";
import moment from "moment";
import { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import UrlPaths from "../../constants/UrlPaths";
import { getWithoutLoading } from "../../services/HttpClient";
import { branchInfo } from "../../signals";
import { tokens } from "../../theme";
import { toVNDCurrency } from "../../utils/CurencyUtil";

const STATISTICS = [
  {
    type: "SESSION",
    totalAmount: 0
  },
  {
    type: "PAYMENT",
    totalAmount: 0
  }
];

const PIE_COLORS = [
  {
    type: "SESSION",
    color: "hsl(162, 70%, 50%)"
  },
  {
    type: "PAYMENT",
    color: "hsl(344, 70%, 50%)"
  }
];
const DEFAULT_COURSE_PRICE = 120000;

const DebtDetails = ({ defaultExpanded }) => {
  const theme = useTheme();
  const colors = tokens(theme.palette.mode);
  const { t } = useTranslation();

  const pagination = {
    pageNumber: 0,
    pageSize: 200
  };
  const [fetching, setFetching] = useState(false);
  const [report, setReport] = useState([]);

  useEffect(() => {
    if (branchInfo.value?.uuid) {
      refreshData();
    }
  }, [branchInfo.value]);

  const refreshData = async () => {
    setFetching(true);
    await Promise.all([
      getWithoutLoading(`${UrlPaths.ADMIN}/invoices`, {
        branchUuid: branchInfo.value.uuid,
        ...pagination,
        invoiceStatus: "IN_PROGRESS"
      }),
      getWithoutLoading(`${UrlPaths.STUDENTS}/debt`, {
        branchUuid: branchInfo.value.uuid,
        status: ""
      })
    ])
      .then(([payments, sessions]) => {
        const { pageSize, pageNumber } = pagination;
        const paymentDebtsAmount = payments.results
          .map((x, index) => ({
            id: pageNumber * pageSize + index + 1,
            ...x
          }))
          .reduce((totalDebt, { totalAmount, paidAmount, discountAmount }) => {
            totalDebt += totalAmount - (paidAmount + discountAmount);
            return totalDebt;
          }, 0);
        const sessionDebtsAmount = sessions
          .map((x, index) => ({ id: index + 1, ...x }))
          .reduce((totalDebAmount, { debtQuantity, packageValue }) => {
            totalDebAmount +=
              debtQuantity * (packageValue ? packageValue.singlePrice : DEFAULT_COURSE_PRICE);
            return totalDebAmount;
          }, 0);
        setReport({
          PAYMENT: paymentDebtsAmount,
          SESSION: sessionDebtsAmount,
          totalDebtAmount: paymentDebtsAmount + sessionDebtsAmount,
          month: moment().month() + 1
        });
        setFetching(false);
      })
      .catch((err) => {
        setFetching(false);
        console.debug(err);
      });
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
                  {t("dashboard.debtDetails.revenue.label")}
                </Typography>
                <Typography variant="h3" fontWeight="bold" color={colors.greenAccent[500]}>
                  {toVNDCurrency(report.totalDebtAmount)}
                </Typography>
              </Grid>
              <Grid item xs={6}>
                <Typography variant="h5" fontWeight="600" color={colors.grey[100]}>
                  {t("dashboard.debtDetails.currentMonth.label")}
                </Typography>
                <Typography variant="h3" fontWeight="bold" color={colors.greenAccent[500]}>
                  {report.month}
                </Typography>
              </Grid>
            </Grid>
          </Box>
          <Box backgroundColor={colors.primary[400]} height="50vh" width="25vw" mb="0.5rem">
            <ResponsivePie
              data={STATISTICS.map(({ type }) => ({
                id: t(`dashboard.debtDetails.${type}.label`),
                label: t(`dashboard.debtDetails.${type}.label`),
                value: report[type] / report.totalDebtAmount,
                color: PIE_COLORS.find((x) => x.type === type).color
              }))}
              valueFormat=" >-.2%"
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
                  direction: "row",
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
          </Box>
        </>
      )}
    </>
  );
};

export default DebtDetails;
