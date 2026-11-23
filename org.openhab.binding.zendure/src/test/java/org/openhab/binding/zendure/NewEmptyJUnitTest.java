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
package org.openhab.binding.zendure;

import com.google.gson.stream.JsonReader;
import java.io.CharArrayReader;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.net.HttpRetryException;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author aploese
 */
public class NewEmptyJUnitTest {
    
    public NewEmptyJUnitTest() {
    }
    
    @BeforeAll
    public static void setUpClass() {
    }
    
    @AfterAll
    public static void tearDownClass() {
    }
    
    @BeforeEach
    public void setUp() {
    }
    
    @AfterEach
    public void tearDown() {
    }

    // TODO add test methods here.
    // The methods must be annotated with annotation @Test. For example:
    //
     @Test
     public void hello() throws Exception {
         String data = "{\"timestamp\":1794559768,\"messageId\":52,\"sn\":\"WOB1NTMCN032746\",\"version\":4,\"product\":\"solarFlow800\",\"properties\":{\"heatState\":0,\"packInputPower\":0,\"outputPackPower\":32,\"outputHomePower\":0,\"remainOutTime\":59940,\"packState\":1,\"electricLevel\":7,\"gridInputPower\":0,\"solarInputPower\":32,\"solarPower1\":32,\"solarPower2\":0,\"pass\":0,\"reverseState\":0,\"socStatus\":0,\"hyperTmp\":2801,\"dataReady\":1,\"gridState\":1,\"BatVolt\":5008,\"socLimit\":2,\"faultLevel\":0,\"acReverse\":0,\"chargeAvailPower\":0,\"dischargeAvailPower\":0,\"derateFlag\":0,\"acMode\":2,\"inputLimit\":0,\"outputLimit\":800,\"socSet\":1000,\"minSoc\":100,\"gridStandard\":0,\"gridReverse\":1,\"inverseMaxPower\":800,\"lampSwitch\":1,\"IOTState\":2,\"factoryModeState\":0,\"OTAState\":0,\"oldMode\":0,\"VoltWakeup\":0,\"bindstate\":1,\"tsZone\":13,\"chargeMaxLimit\":800,\"smartMode\":1,\"phaseSwitch\":1,\"batCalTime\":60,\"socCompSwitch\":0,\"reset\":0,\"packNum\":1,\"rssi\":-82,\"is_error\":0},\"packData\":[{\"sn\":\"CO4EHNA9N232163\",\"packType\":70,\"socLevel\":7,\"state\":1,\"power\":14,\"maxTemp\":2781,\"totalVol\":4990,\"batcur\":3,\"maxVol\":334,\"minVol\":332,\"softVersion\":4354}]}";
                         JsonReader reader = new JsonReader(new StringReader(data));
                if (!reader.hasNext()) {
                    throw new RuntimeException("Empty!");
                }
                //heatStae is missing
                
                reader.beginObject();
                String name = reader.nextName();

//         fail();
     }
}
