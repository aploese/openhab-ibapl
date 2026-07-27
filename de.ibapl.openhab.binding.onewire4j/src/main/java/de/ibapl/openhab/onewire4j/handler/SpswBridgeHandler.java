/*
 * OH IBAPL  - OpenHAB bindings for various IB APL drivers, https://github.com/aploese/openhab-ibapl/
 * Copyright (C) 2024-2026, Arne Plöse and individual contributors as indicated
 * by the @authors tag. See the copyright.txt in the distribution for a
 * full listing of individual contributors.
 *
 * This is free software; you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as
 * published by the Free Software Foundation; either version 3 of
 * the License, or (at your option) any later version.
 *
 * This software is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this software; if not, write to the Free
 * Software Foundation, Inc., 51 Franklin St, Fifth Floor, Boston, MA
 * 02110-1301 USA, or see the FSF site: http://www.fsf.org.
 */
package de.ibapl.openhab.onewire4j.handler;

import de.ibapl.onewire4j.AdapterFactory;
import de.ibapl.onewire4j.OneWireAdapter;
import de.ibapl.onewire4j.container.OneWireContainer;
import de.ibapl.onewire4j.container.TemperatureContainer;
import de.ibapl.onewire4j.request.data.SearchCommand;
import de.ibapl.openhab.onewire4j.OneWire4JBindingConstants;
import de.ibapl.spsw.api.SerialPortSocket;
import de.ibapl.spsw.api.SerialPortSocketFactory;
import de.ibapl.spsw.logging.LogExplainRead;
import de.ibapl.spsw.logging.LogExplainWrite;
import de.ibapl.spsw.logging.LoggingSerialPortSocket;
import de.ibapl.spsw.logging.TimeStampLogging;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.openhab.core.config.core.Configuration;
import org.openhab.core.thing.Bridge;
import org.openhab.core.thing.ChannelUID;
import org.openhab.core.thing.Thing;
import org.openhab.core.thing.ThingStatus;
import org.openhab.core.thing.ThingStatusDetail;
import org.openhab.core.thing.ThingTypeUID;
import org.openhab.core.thing.binding.BaseBridgeHandler;
import org.openhab.core.thing.binding.ThingHandler;
import org.openhab.core.types.Command;

/**
 *
 * @author aploese@gmx.de - Initial contribution
 */
public class SpswBridgeHandler extends BaseBridgeHandler {

    private final List<SerialPortSocketFactory> serialPortSocketFactories;

    public static final Set<ThingTypeUID> SUPPORTED_THING_TYPES_UIDS;

    static {
        Set<ThingTypeUID> result = new HashSet<>();
        for (OneWire4JBindingConstants.ThingTypes type : OneWire4JBindingConstants.ThingTypes.values()) {
            if (type.isBridge == false) {
                result.add(type.thingTypeUID);
            }
        }
        SUPPORTED_THING_TYPES_UIDS = Collections.unmodifiableSet(result);
    }

    private static final String PORT_PARAM = "port";
    private static final String REFRESH_RATE_PARAM = "refreshrate";
    private static final String LOG_SERIAL_PORT_PARAM = "logSerialPort";

    private static final Logger LOGGER = Logger.getLogger("d.i.o.ow.h.SpswBridgeHandler");

    private String port;
    private BigDecimal refreshRate;
    private boolean logSerialPort;
    private LogExplainRead logExplainRead;
    private LogExplainWrite logExplainWrite;

    private ScheduledFuture<?> refreshJob;
    private OneWireAdapter oneWireAdapter;

    public SpswBridgeHandler(Bridge bridge, List<SerialPortSocketFactory> serialPortSocketFactories) {
        super(bridge);
        this.serialPortSocketFactories = serialPortSocketFactories;
    }

    @Override
    public void handleCommand(ChannelUID channelUID, Command command) {
        // TODO Auto-generated method stub

    }

    @Override
    public void initialize() {
        LOGGER.info("Initializing SpswBridgeHandler.");

        Configuration config = getThing().getConfiguration();

        port = (String) config.get(PORT_PARAM);
        refreshRate = (BigDecimal) config.get(REFRESH_RATE_PARAM);
        if (refreshRate == null) {
            refreshRate = BigDecimal.valueOf(60);
            config.put(REFRESH_RATE_PARAM, refreshRate);
        }

        if (!config.containsKey(LOG_SERIAL_PORT_PARAM)) {
            logSerialPort = false;
        } else {
            logSerialPort = ((Boolean) config.get(LOG_SERIAL_PORT_PARAM));
        }

        try {
            oneWireAdapter = new AdapterFactory().open(createSerialPort(), 3);
            LOGGER.log(Level.INFO, "Onewire adapter opend port: {0}", port);
        } catch (IOException | IllegalStateException e) {
            updateStatus(ThingStatus.OFFLINE, ThingStatusDetail.COMMUNICATION_ERROR, e.getMessage());
            LOGGER.log(Level.SEVERE, "Could not open Onewire adapter", e);
            if (oneWireAdapter != null) {
                try {
                    oneWireAdapter.close();
                    oneWireAdapter = null;
                } catch (Exception ex) {
                    oneWireAdapter = null;
                    LOGGER.log(Level.SEVERE, "Could not shutdown Onewire adapter", ex);
                }
            }
            return;
        }

        //TODO
        boolean ppN;
        try {
            ppN = TemperatureContainer.isAnyTempDeviceUsingParasitePower(oneWireAdapter);
        } catch (IOException e) {
            // TODO: handle exception
            ppN = true;
        }

        refreshJob = scheduler.scheduleWithFixedDelay(this::scheduledAquireData, 0, refreshRate.intValue(), TimeUnit.SECONDS);

        LOGGER.info("Onewire adapter ONLINE");
    }

    public void scheduledAquireData() {
        try {
            final boolean parasitePowerNeeded = true;
            try {
                TemperatureContainer.sendDoConvertRequestToAll(oneWireAdapter, parasitePowerNeeded);
            } catch (IOException e) {
                LOGGER.log(Level.WARNING, "Could not request parasite power needed", e);
            } catch (RuntimeException e) {
                LOGGER.log(Level.SEVERE, "Could not request parasite power needed due to RuntimeException", e);
                try {
                    TemperatureContainer.sendDoConvertRequestToAll(oneWireAdapter, parasitePowerNeeded);
                } catch (Exception ex) {
                    updateStatus(ThingStatus.OFFLINE);
                    LOGGER.log(Level.SEVERE, "Could not request parasite power needed RuntimeException -> exception - giving up for now!", e);
                }
            }

            for (Thing t : getThing().getThings()) {
                if (ThingStatusDetail.DISABLED.equals(t.getStatusInfo().getStatusDetail())) {
                    continue; //just skip this thing
                }
                final ThingHandler thingHandler = t.getHandler();
                //In case of an error try 3 times to readout the device
                for (int i = 0; i < 3; i++) {
                    try {
                        if (thingHandler instanceof TemperatureHandler temperatureHandler) {
                            temperatureHandler.readDevice(oneWireAdapter);
                            break;
                        } else if (thingHandler instanceof HumidityHandler humidityHandler) {
                            humidityHandler.readDevice(oneWireAdapter);
                            break;
                        }
                    } catch (IOException ioe) {
                        handleIOException(ioe);
                    } catch (Throwable throwable) {
                        if (i < 2) {
                            logExplainRead.explainRead(throwable);
                            LOGGER.log(Level.WARNING, "Could not read Device in round(max 3): " + i, t);
                        } else {
                            logExplainRead.explainRead(throwable);
                            LOGGER.log(Level.WARNING, "Could not read Device, max(3) tries reached!", t);
                        }
                    }
                }
            }
            updateStatus(ThingStatus.ONLINE);
        } catch (Throwable t) {
            // something serious happend for this bridge
            updateStatus(ThingStatus.OFFLINE);
            LOGGER.log(Level.SEVERE, "Throwable in scheduledAquireData!", t);
        }
    }

    @Override
    public void dispose() {
        LOGGER.info("Close Onewire adapter");

        if (refreshJob != null) {
            refreshJob.cancel(true);
        }
        if (oneWireAdapter != null) {
            try {
                oneWireAdapter.close();
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Could not shutdown Onewire adapter", e);
            }
            oneWireAdapter = null;
        }
        LOGGER.info("Onewire adapter closed");
    }

    public void discover(Consumer<OneWireContainer> consumer) throws IOException {
        oneWireAdapter.searchDevices(SearchCommand.SEARCH_ROM, consumer);
    }

    private SerialPortSocket createSerialPort() throws IOException {
        for (SerialPortSocketFactory spsf : serialPortSocketFactories) {
            try {
                final SerialPortSocket serialPortSocket = spsf.open(port);
                if (logSerialPort) {
                    //Wrap socket with logger
                    final String opendString = DateTimeFormatter.ISO_INSTANT.format(Instant.now());
                    LoggingSerialPortSocket result = LoggingSerialPortSocket.wrapWithHexOutputStream(serialPortSocket,
                            new FileOutputStream("OneWire_SpswBridgeHandler_" + opendString + ".log.txt"),
                            false,
                            TimeStampLogging.UTC);
                    logExplainRead = result;
                    logExplainWrite = result;
                    return result;
                } else {
                    logExplainRead = null;
                    logExplainWrite = null;
                    return serialPortSocket;
                }
            } catch (Exception e) {
                LOGGER.log(Level.INFO, "Can't use spsw factory: " + spsf, e);
            }
        }
        throw new RuntimeException("No useable spsw factory found");
    }

    private void handleIOException(IOException ioe) {
        //TODO This might be not correct for write
        logExplainRead.explainRead(ioe);
        LOGGER.log(Level.SEVERE, "Got IOE in oneWireAdapter", ioe);
        try {
            oneWireAdapter.sendReset();
            return;
        } catch (IOException e) {
        }
        //Delete any reference to oneWireAdapter, so gc can pick it up.
        oneWireAdapter = null;
        //Try to run garbage collection
        LOGGER.log(Level.SEVERE, "set oneWireAdapter to null and run gc first time");
        System.gc();
        LOGGER.log(Level.SEVERE, "gc ran first time, wait 5s");
        try {
            Thread.sleep(5000);//try to recover => 5 s rest
        } catch (InterruptedException ex) {
            //nothing to do
        }
        //Try to run garbage collection again ... sometimes only this will pick it up
        LOGGER.log(Level.SEVERE, "set oneWireAdapter to null and run gc second time");
        System.gc();
        LOGGER.log(Level.SEVERE, "gc ran second time, try to create new oneWireAdapter");
        try {
            oneWireAdapter = new AdapterFactory().open(createSerialPort(), 3);
            LOGGER.log(Level.SEVERE, "Onewire adapter opend port: {0}", port);
        } catch (IOException e) {
            updateStatus(ThingStatus.OFFLINE, ThingStatusDetail.COMMUNICATION_ERROR, e.getMessage());
            LOGGER.log(Level.SEVERE, "Can't reopen Serial port", e);
        }
        LOGGER.log(Level.SEVERE, "Creating new oneWireAdapter succeeded");
    }

}