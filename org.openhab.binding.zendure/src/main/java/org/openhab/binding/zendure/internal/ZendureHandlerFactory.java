/*
 * OH IBAPL  - OpenHAB bindings for various IB APL drivers, https://github.com/aploese/openhab-ibapl/
 * Copyright (C) 2026, Arne Plöse and individual contributors as indicated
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
package org.openhab.binding.zendure.internal;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;
import org.openhab.binding.zendure.internal.ZendureBindingConstants.ThingType;
import org.openhab.binding.zendure.internal.handler.GenericZendureDeviceHandler;
import org.openhab.binding.zendure.internal.provider.ZendureTranslationProvider;
import org.openhab.core.thing.Bridge;
import org.openhab.core.thing.Thing;
import org.openhab.core.thing.ThingTypeUID;
import org.openhab.core.thing.binding.BaseThingHandlerFactory;
import org.openhab.core.thing.binding.ThingHandler;
import org.openhab.core.thing.binding.ThingHandlerFactory;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The {@link ZendureHandlerFactory} is responsible for creating things and
 * thing handlers. It is completely boiler-plate and nothing special at all.
 *
 * @author Arne Plöse - Initial contribution
 */
@NonNullByDefault
@Component(configurationPid = "binding." + ZendureBindingConstants.BINDING_ID, service = ThingHandlerFactory.class)
public class ZendureHandlerFactory extends BaseThingHandlerFactory {

    private final Logger logger = LoggerFactory.getLogger(ZendureHandlerFactory.class);
    private ZendureTranslationProvider translationProvider;

    @Activate
    public ZendureHandlerFactory(@Reference ZendureTranslationProvider translationProvider) {
        this.translationProvider = translationProvider;
    }

    @Override
    public boolean supportsThingType(ThingTypeUID thingTypeUID) {
        return ThingType.supportsThingType(thingTypeUID);
    }

    @Override
    protected @Nullable ThingHandler createHandler(Thing thing) {
        final ThingType thingType = ThingType.find(thing.getThingTypeUID());
        logger.debug("Create Thing Handler for {}", thingType);
        if (thingType == null) {
            logger.warn("Zendure Handler -> thing type {} not found", thingType);
            return null;
        }
        switch (thingType) {
            case SOLAR_FLOW_800 -> {
                return new GenericZendureDeviceHandler((Bridge) thing, thingType);
            }
            case SOLAR_FLOW_800_PRO -> {
                return new GenericZendureDeviceHandler((Bridge) thing, thingType);
            }
            case SOLAR_FLOW_1600AC_PLUS -> {
                return new GenericZendureDeviceHandler((Bridge) thing, thingType);
            }
            default -> {
                logger.warn("Zendure Handler -> thing type {} not implemented", thingType);
                return null;
            }
        }
    }
}
