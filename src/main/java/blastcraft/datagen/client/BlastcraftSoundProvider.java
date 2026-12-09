package blastcraft.datagen.client;

import blastcraft.Blastcraft;
import blastcraft.registers.BlastcraftSounds;
import net.minecraft.data.PackOutput;
import voltaic.datagen.utils.client.BaseSoundProvider;

public class BlastcraftSoundProvider extends BaseSoundProvider {

    // 1.21.4: the ExistingFileHelper parameter is gone along with the helper.
    public BlastcraftSoundProvider(PackOutput output) {
	super(output, Blastcraft.ID);
    }

    @Override
    public void registerSounds() {
	add(BlastcraftSounds.SOUND_BLASTCOMPRESSOR);
    }

}
