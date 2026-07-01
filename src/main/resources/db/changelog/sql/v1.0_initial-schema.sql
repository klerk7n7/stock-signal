CREATE SCHEMA IF NOT EXISTS fund_invest;

CREATE TABLE IF NOT EXISTS fund_invest.candles (
    id SERIAL PRIMARY KEY,
    figi VARCHAR(100),
    interval VARCHAR(10),
    trade_date DATE,
    open_price DECIMAL(12,4),
    close_price DECIMAL(12,4),
    high_price DECIMAL(12,4),
    low_price DECIMAL(12,4),
    volume DECIMAL(12,4),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE fund_invest.candles IS 'Таблица для хранения свечных данных по финансовым инструментам';
COMMENT ON COLUMN fund_invest.candles.id IS 'Уникальный идентификатор записи (автоинкрементный)';
COMMENT ON COLUMN fund_invest.candles.figi IS 'Глобальный уникальный идентификатор финансового инструмента';
COMMENT ON COLUMN fund_invest.candles.interval IS 'Интервал свечи: 1min, 5min, 15min, 1h, 4h, 1d, 1w, 1M';
COMMENT ON COLUMN fund_invest.candles.trade_date IS 'Дата торгового периода. Для дневных свечей - дата торгов, для внутридневных - дата начала интервала';
COMMENT ON COLUMN fund_invest.candles.open_price IS 'Цена открытия (первая цена в заданном временном интервале)';
COMMENT ON COLUMN fund_invest.candles.close_price IS 'Цена закрытия (последняя цена в заданном временном интервале)';
COMMENT ON COLUMN fund_invest.candles.high_price IS 'Максимальная цена за временной интервал свечи';
COMMENT ON COLUMN fund_invest.candles.low_price IS 'Минимальная цена за временной интервал свечи';
COMMENT ON COLUMN fund_invest.candles.volume IS 'Объем торгов за период свечи (в лотах или штуках, в зависимости от типа инструмента)';
COMMENT ON COLUMN fund_invest.candles.created_at IS 'Дата создания записи';
COMMENT ON COLUMN fund_invest.candles.updated_at IS 'Дата последнего обновления';

CREATE UNIQUE INDEX idx_candles_figi_date ON fund_invest.candles(figi, trade_date);
COMMENT ON INDEX fund_invest.idx_candles_figi_date IS 'Индекс для ускорения выборок по инструменту и дате';

ALTER TABLE fund_invest.candles ADD CONSTRAINT chk_interval
CHECK (interval IN ('1min', '5min', '15min', '1h', '4h', '1d', '1w', '1M'));
COMMENT ON CONSTRAINT chk_interval ON fund_invest.candles IS 'Проверка допустимых значений интервалов свечей';

CREATE OR REPLACE FUNCTION fund_invest.update_updated_at()
RETURNS TRIGGER AS
'
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
'
LANGUAGE plpgsql;

CREATE TRIGGER trg_candles_updated_at
BEFORE UPDATE ON fund_invest.candles
FOR EACH ROW
EXECUTE FUNCTION fund_invest.update_updated_at();


CREATE TABLE IF NOT EXISTS fund_invest.instruments (
    id SERIAL PRIMARY KEY,
    figi VARCHAR(12) NOT NULL UNIQUE,
    ticker VARCHAR(20) NOT NULL,
    class_code VARCHAR(15) NOT NULL,
    isin VARCHAR(12) NOT NULL,
    lot INTEGER NOT NULL,
    currency VARCHAR(3) NOT NULL,
    exchange VARCHAR(30) NOT NULL,
    name VARCHAR(100) NOT NULL,
    ipo_date TIMESTAMP WITH TIME ZONE,
    issue_size BIGINT,
    country_of_risk VARCHAR(2) NOT NULL,
    sector VARCHAR(30),
    share_type VARCHAR(20) NOT NULL,
    trading_status VARCHAR(100) NOT NULL,
    div_yield_flag BOOLEAN NOT NULL DEFAULT FALSE,
    for_qual_investor_flag BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE fund_invest.instruments IS 'Таблица финансовых инструментов';

COMMENT ON COLUMN fund_invest.instruments.figi IS 'Глобальный идентификатор инструмента (Financial Instrument Global Identifier)';
COMMENT ON COLUMN fund_invest.instruments.ticker IS 'Биржевой тикер инструмента';
COMMENT ON COLUMN fund_invest.instruments.class_code IS 'Код класса инструмента';
COMMENT ON COLUMN fund_invest.instruments.isin IS 'Международный идентификатор ценной бумаги';
COMMENT ON COLUMN fund_invest.instruments.lot IS 'Размер лота (минимальное количество для сделки)';
COMMENT ON COLUMN fund_invest.instruments.currency IS 'Валюта номинала инструмента';
COMMENT ON COLUMN fund_invest.instruments.exchange IS 'Биржа основного листинга';
COMMENT ON COLUMN fund_invest.instruments.name IS 'Полное название эмитента';
COMMENT ON COLUMN fund_invest.instruments.ipo_date IS 'Дата первичного размещения (IPO)';
COMMENT ON COLUMN fund_invest.instruments.issue_size IS 'Общий объем выпуска (количество акций)';
COMMENT ON COLUMN fund_invest.instruments.country_of_risk IS 'Страна риска (код страны)';
COMMENT ON COLUMN fund_invest.instruments.sector IS 'Отрасль экономики';
COMMENT ON COLUMN fund_invest.instruments.share_type IS 'Тип акции (обыкновенная/привилегированная)';
COMMENT ON COLUMN fund_invest.instruments.trading_status IS 'Текущий статус торгов';
COMMENT ON COLUMN fund_invest.instruments.div_yield_flag IS 'Флаг наличия дивидендных выплат';
COMMENT ON COLUMN fund_invest.instruments.for_qual_investor_flag IS 'Доступен только для квалифицированных инвесторов';
COMMENT ON COLUMN fund_invest.instruments.created_at IS 'Дата создания записи';
COMMENT ON COLUMN fund_invest.instruments.updated_at IS 'Дата последнего обновления';

CREATE INDEX idx_instruments_figi ON fund_invest.instruments (figi);
CREATE INDEX idx_instruments_ticker ON fund_invest.instruments (ticker);
CREATE INDEX idx_instruments_isin ON fund_invest.instruments (isin);
CREATE INDEX idx_instruments_exchange ON fund_invest.instruments (exchange);
CREATE INDEX idx_instruments_country ON fund_invest.instruments (country_of_risk);
CREATE INDEX idx_instruments_sector ON fund_invest.instruments (sector);

CREATE TRIGGER trg_instruments_updated_at
BEFORE UPDATE ON fund_invest.instruments
FOR EACH ROW
EXECUTE FUNCTION fund_invest.update_updated_at();

CREATE TABLE IF NOT EXISTS fund_invest.financial_reports (
    id SERIAL PRIMARY KEY,
    ticker VARCHAR(20),
    year NUMERIC(5),
    report_date DATE NOT NULL,
    revenue NUMERIC(15, 4),
    operating_income NUMERIC(15, 4),
    ebitda NUMERIC(15, 4),
    net_income NUMERIC(15, 4),
    ocf NUMERIC(15, 4),
    capex NUMERIC(15, 4),
    fcf NUMERIC(15, 4),
    div_yield VARCHAR(50),
    div_payout_ratio VARCHAR(50),
    opex NUMERIC(15, 4),
    amortization NUMERIC(15, 4),
    employment_expenses NUMERIC(15, 2),
    assets NUMERIC(15, 4),
    net_assets NUMERIC(15, 4),
    debt NUMERIC(15, 4),
    cash NUMERIC(15, 4),
    net_debt NUMERIC(15, 4),
    common_share NUMERIC(15, 4),
    number_of_shares NUMERIC(15, 4),
    free_float NUMERIC(15, 4),
    market_cap NUMERIC(15, 4),
    ev NUMERIC(15, 4),
    book_value NUMERIC(15, 4),
    eps NUMERIC(15, 4),
    fcf_share NUMERIC(15, 4),
    bv_share NUMERIC(15, 4),
    ebitda_margin NUMERIC(15, 4),
    net_margin VARCHAR(50),
    fcf_yield VARCHAR(50),
    roe NUMERIC(15, 4),
    roa VARCHAR(50),
    pe NUMERIC(15, 4),
    pfcf NUMERIC(15, 4),
    ps NUMERIC(15, 4),
    pbv NUMERIC(15, 4),
    ev_ebitda NUMERIC(15, 4),
    debt_ebitda NUMERIC(15, 4),
    r_and_d_capex VARCHAR(50),
    capex_revenue VARCHAR(50),
    CONSTRAINT uq_ticker_year_report_date UNIQUE (ticker, year, report_date)
);

-- Добавление комментариев для всех колонок
COMMENT ON TABLE fund_invest.financial_reports IS 'Финансовая отчетность компаний по данным Smart-Lab';
COMMENT ON COLUMN fund_invest.financial_reports.id IS 'Уникальный идентификатор записи';
COMMENT ON COLUMN fund_invest.financial_reports.ticker IS 'Биржевой тикер компании';
COMMENT ON COLUMN fund_invest.financial_reports.year IS 'Год отчета';
COMMENT ON COLUMN fund_invest.financial_reports.report_date IS 'Дата отчетного периода (YYYY-MM-DD)';
COMMENT ON COLUMN fund_invest.financial_reports.revenue IS 'Выручка (объем продаж компании)';
COMMENT ON COLUMN fund_invest.financial_reports.operating_income IS 'Операционная прибыль (прибыль от основной деятельности)';
COMMENT ON COLUMN fund_invest.financial_reports.ebitda IS 'Прибыль до вычета процентов, налогов и амортизации (Earnings Before Interest, Taxes, Depreciation, and Amortization)';
COMMENT ON COLUMN fund_invest.financial_reports.net_income IS 'Чистая прибыль (прибыль после всех вычетов и налогов)';
COMMENT ON COLUMN fund_invest.financial_reports.ocf IS 'Операционный денежный поток (Operating Cash Flow)';
COMMENT ON COLUMN fund_invest.financial_reports.capex IS 'Капитальные затраты (Capital Expenditures)';
COMMENT ON COLUMN fund_invest.financial_reports.fcf IS 'Свободный денежный поток (Free Cash Flow = OCF - CAPEX)';
COMMENT ON COLUMN fund_invest.financial_reports.div_yield IS 'Дивидендная доходность (%)';
COMMENT ON COLUMN fund_invest.financial_reports.div_payout_ratio IS 'Коэффициент выплаты дивидендов (отношение дивидендов к чистой прибыли, %)';
COMMENT ON COLUMN fund_invest.financial_reports.opex IS 'Операционные расходы (Operating Expenses)';
COMMENT ON COLUMN fund_invest.financial_reports.amortization IS 'Амортизация нематериальных активов';
COMMENT ON COLUMN fund_invest.financial_reports.employment_expenses IS 'Расходы на персонал (заработная плата, соц. выплаты)';
COMMENT ON COLUMN fund_invest.financial_reports.assets IS 'Суммарные активы (все ресурсы компании)';
COMMENT ON COLUMN fund_invest.financial_reports.net_assets IS 'Чистые активы (активы минус обязательства)';
COMMENT ON COLUMN fund_invest.financial_reports.debt IS 'Общая сумма долговых обязательств';
COMMENT ON COLUMN fund_invest.financial_reports.cash IS 'Денежные средства и их эквиваленты';
COMMENT ON COLUMN fund_invest.financial_reports.net_debt IS 'Чистый долг (обязательства минус денежные средства)';
COMMENT ON COLUMN fund_invest.financial_reports.common_share IS 'Стоимость обыкновенных акций';
COMMENT ON COLUMN fund_invest.financial_reports.number_of_shares IS 'Общее количество выпущенных акций';
COMMENT ON COLUMN fund_invest.financial_reports.free_float IS 'Доля акций в свободном обращении (%)';
COMMENT ON COLUMN fund_invest.financial_reports.market_cap IS 'Рыночная капитализация (цена акции * количество акций)';
COMMENT ON COLUMN fund_invest.financial_reports.ev IS 'Стоимость компании (Enterprise Value = Рыночная капитализация + Чистый долг)';
COMMENT ON COLUMN fund_invest.financial_reports.book_value IS 'Балансовая стоимость активов (активы минус нематериальные активы и обязательства)';
COMMENT ON COLUMN fund_invest.financial_reports.eps IS 'Прибыль на акцию (Earnings Per Share = Чистая прибыль / Количество акций)';
COMMENT ON COLUMN fund_invest.financial_reports.fcf_share IS 'Свободный денежный поток на акцию (FCF / Количество акций)';
COMMENT ON COLUMN fund_invest.financial_reports.bv_share IS 'Балансовая стоимость на акцию (Book Value Per Share)';
COMMENT ON COLUMN fund_invest.financial_reports.ebitda_margin IS 'Рентабельность по EBITDA (EBITDA / Выручка, %)';
COMMENT ON COLUMN fund_invest.financial_reports.net_margin IS 'Чистая рентабельность (Чистая прибыль / Выручка, %)';
COMMENT ON COLUMN fund_invest.financial_reports.fcf_yield IS 'Доходность свободного денежного потока (FCF / Рыночная капитализация, %)';
COMMENT ON COLUMN fund_invest.financial_reports.roe IS 'Рентабельность собственного капитала (Return on Equity = Чистая прибыль / Собственный капитал, %)';
COMMENT ON COLUMN fund_invest.financial_reports.roa IS 'Рентабельность активов (Return on Assets = Чистая прибыль / Активы, %)';
COMMENT ON COLUMN fund_invest.financial_reports.pe IS 'Коэффициент P/E (Цена акции / Прибыль на акцию)';
COMMENT ON COLUMN fund_invest.financial_reports.pfcf IS 'Коэффициент P/FCF (Цена акции / Свободный денежный поток на акцию)';
COMMENT ON COLUMN fund_invest.financial_reports.ps IS 'Коэффициент P/S (Рыночная капитализация / Выручка)';
COMMENT ON COLUMN fund_invest.financial_reports.pbv IS 'Коэффициент P/BV (Цена акции / Балансовая стоимость на акцию)';
COMMENT ON COLUMN fund_invest.financial_reports.ev_ebitda IS 'Мультипликатор EV/EBITDA (Стоимость компании / EBITDA)';
COMMENT ON COLUMN fund_invest.financial_reports.debt_ebitda IS 'Коэффициент долговой нагрузки (Чистый долг / EBITDA)';
COMMENT ON COLUMN fund_invest.financial_reports.r_and_d_capex IS 'Доля расходов на НИОКР в капитальных затратах (%)';
COMMENT ON COLUMN fund_invest.financial_reports.capex_revenue IS 'Интенсивность капитальных затрат (CAPEX / Выручка, %)';


CREATE TABLE IF NOT EXISTS fund_invest.analisys_strategy (
    id SERIAL PRIMARY KEY,
    ticker VARCHAR(20),
    analysis_date DATE NOT NULL,
    strategy VARCHAR(100),
    analysis_result VARCHAR(1500),
    hold_price NUMERIC(15, 4),
    sell_price NUMERIC(15, 4),
    buy_price NUMERIC(15, 4),
    CONSTRAINT uq_ticker_analysis_date_strategy UNIQUE (ticker, analysis_date, strategy)
);

COMMENT ON TABLE fund_invest.analisys_strategy IS 'Таблица для хранения результатов анализа стратегий инвестирования';

COMMENT ON COLUMN fund_invest.analisys_strategy.id IS 'Уникальный идентификатор записи';
COMMENT ON COLUMN fund_invest.analisys_strategy.ticker IS 'Биржевой тикер анализируемого инструмента';
COMMENT ON COLUMN fund_invest.analisys_strategy.analysis_date IS 'Дата проведения анализа';
COMMENT ON COLUMN fund_invest.analisys_strategy.strategy IS 'Стратегия для анализа инструмента';
COMMENT ON COLUMN fund_invest.analisys_strategy.analysis_result IS 'Текстовый результат анализа (выводы, обоснование)';
COMMENT ON COLUMN fund_invest.analisys_strategy.hold_price IS 'Рекомендуемая цена для удержания позиции';
COMMENT ON COLUMN fund_invest.analisys_strategy.sell_price IS 'Рекомендуемая цена для продажи';
COMMENT ON COLUMN fund_invest.analisys_strategy.buy_price IS 'Рекомендуемая цена для покупки';